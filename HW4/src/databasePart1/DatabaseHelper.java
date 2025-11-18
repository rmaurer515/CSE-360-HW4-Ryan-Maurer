package databasePart1;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.UUID;

import application.User;
import application.Answer;
import application.Answers;
import application.Message;
import application.Question;
import application.Questions;
import application.Review;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.List;
import java.util.ArrayList;

/**
 * The DatabaseHelper class is responsible for managing the connection to the database,
 * performing operations such as user registration, login validation, and handling invitation codes.
 */
public class DatabaseHelper {

	// JDBC driver name and database URL 
	static final String JDBC_DRIVER = "org.h2.Driver";   
	static final String DB_URL = "jdbc:h2:~/FoundationDatabase";  

	//  Database credentials 
	static final String USER = "sa"; 
	static final String PASS = ""; 

	private Connection connection = null;
	private Statement statement = null; 
	//	PreparedStatement pstmt

	public void connectToDatabase() throws SQLException {
		try {
			Class.forName(JDBC_DRIVER); // Load the JDBC driver
			System.out.println("Connecting to database...");
			connection = DriverManager.getConnection(DB_URL, USER, PASS);
			statement = connection.createStatement(); 
			// You can use this command to clear the database and restart from fresh.
			//statement.execute("DROP ALL OBJECTS");

			createTables();  // Create the necessary tables if they don't exist
		} catch (ClassNotFoundException e) {
			System.err.println("JDBC Driver not found: " + e.getMessage());
		}
	}

	private void createTables() throws SQLException {
		String userTable = "CREATE TABLE IF NOT EXISTS cse360users ("
			+ "id INT AUTO_INCREMENT PRIMARY KEY, "
			+ "firstName VARCHAR(255), "
			+ "lastName VARCHAR(255), "
			+ "email VARCHAR(255) UNIQUE, "
			+ "userName VARCHAR(255) UNIQUE, "
			+ "password VARCHAR(255), "
			+ "role VARCHAR(255), "
			+ "reviewerrequeststatus VARCHAR(32), "
			+ "isOneTimePass BOOLEAN)";
		statement.execute(userTable);
		
		// Create the invitation codes table
	    String invitationCodesTable = "CREATE TABLE IF NOT EXISTS InvitationCodes ("
	        + "code VARCHAR(10) PRIMARY KEY, "
	    	+ "expiration TIMESTAMP, "
	        + "isUsed BOOLEAN DEFAULT FALSE)";
	    statement.execute(invitationCodesTable);
	
	    // Creates a table to store questions and ties the question to the student who asked the question
	    // ****(Referenced pre-existing tables and consulted ChatGPT to fill in gaps in database knowledge)
	    String questionsTable = "CREATE TABLE IF NOT EXISTS questions ("
	    	+ "id INT AUTO_INCREMENT PRIMARY KEY, "
	        + "student VARCHAR(255) NOT NULL, "
	        + "title VARCHAR(255) NOT NULL, "
	        + "questionText VARCHAR(500) NOT NULL, "
	        + "createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
	        + "updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
	        + "isResolved BOOLEAN DEFAULT FALSE, "
	        + "resolvedBy INT,"
	        + "CONSTRAINT fk_questions_author FOREIGN KEY (student) REFERENCES cse360users(userName))";
		statement.execute(questionsTable);
	    
	    // Creates a table to store answers and ties the answer to a specific question and student who answered
	    // ****(Referenced pre-existing tables and consulted ChatGPT to fill in gaps in database knowledge)
		String answersTable = "CREATE TABLE IF NOT EXISTS answers ("
			+ "id INT AUTO_INCREMENT PRIMARY KEY, "
	        + "questionID INT NOT NULL, "
	        + "student VARCHAR(255) NOT NULL, "
	        + "answerText VARCHAR(500) NOT NULL, "
	        + "createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
	        + "updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
	        + "seen BOOLEAN DEFAULT FALSE, "
	        + "CONSTRAINT fk_answers_question FOREIGN KEY (questionID) REFERENCES questions(id) ON DELETE CASCADE, "
	        + "CONSTRAINT fk_answers_author FOREIGN KEY (student) REFERENCES cse360users(userName))";
		statement.execute(answersTable);
		
        String reviewsTable = "CREATE TABLE IF NOT EXISTS reviews ("
            + "id INT AUTO_INCREMENT PRIMARY KEY, "
            + "reviewer VARCHAR(255) NOT NULL, "
            + "targetType VARCHAR(10) NOT NULL, "
            + "questionID INT, "
            + "answerID INT, "
            + "body VARCHAR(1000) NOT NULL, "
            + "createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
            + "updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
            + "CONSTRAINT fk_reviews_reviewer FOREIGN KEY (reviewer) REFERENCES cse360users(userName), "
            + "CONSTRAINT fk_reviews_question FOREIGN KEY (questionID) REFERENCES questions(id) ON DELETE CASCADE, "
            + "CONSTRAINT fk_reviews_answer FOREIGN KEY (answerID) REFERENCES answers(id) ON DELETE CASCADE,"
            + "countMsgRelated INT)";
        statement.execute(reviewsTable);
		
		// Creates a table to store the private messages
		String messagesTable = "CREATE TABLE IF NOT EXISTS Messages ("
			+ "id INT AUTO_INCREMENT PRIMARY KEY, "
			+ "userFrom VARCHAR(255) NOT NULL, "
			+ "userTo VARCHAR(255) NOT NULL, "
			+ "message VARCHAR(500) NOT NULL, "
			+ "createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
			+ "replyToID INT, "
			+ "questionID INT, "
			+ "reviewID INT,"
			+ "seen BOOLEAN DEFAULT FALSE)";
		statement.execute(messagesTable);
		
		// Creates a table to track student-reviewer trust and rating. unique rows are based on student-reviewer pairs
		String reviewerTable = "CREATE TABLE IF NOT EXISTS reviewers ("
			+ "student VARCHAR(255) NOT NULL, "
			+ "reviewer VARCHAR(255) NOT NULL, "
			+ "trusted BOOLEAN NOT NULL DEFAULT FALSE, "
			+ "rating INT DEFAULT 3 CHECK (rating BETWEEN 1 AND 5), "
			+ "PRIMARY KEY (student, reviewer),"
			+ "CONSTRAINT fk_student FOREIGN KEY (student) REFERENCES cse360users(userName) ON DELETE CASCADE,"
			+ "CONSTRAINT fk_reviewer FOREIGN KEY (reviewer) REFERENCES cse360users(userName) ON DELETE CASCADE)";
		statement.execute(reviewerTable);
	    
	    // Creates an index to manage and sort answers by questionID and creation date
	    // ****(Consulted ChatGPT to fill in gaps in database management knowledge)
	    //String idxAnswers = "CREATE INDEX IF NOT EXISTS idx_answers_qid_created ON answers(questionID, createdAt)";
	    //statement.execute(idxAnswers);
	}

	// Check if the database is empty
	public boolean isDatabaseEmpty() throws SQLException {
		String query = "SELECT COUNT(*) AS count FROM cse360users";
		ResultSet resultSet = statement.executeQuery(query);
		if (resultSet.next()) {
			return resultSet.getInt("count") == 0;
		}
		return true;
	}

	// Registers a new user in the database.
	public void register(User user) throws SQLException {
		String insertUser = "INSERT INTO cse360users (firstName, lastName, email, userName, password, role, isOneTimePass) VALUES (?, ?, ?, ?, ?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(insertUser)) {
			pstmt.setString(1, user.getFirstName());
			pstmt.setString(2, user.getLastName());
			pstmt.setString(3, user.getEmail());
			pstmt.setString(4, user.getUserName());
			pstmt.setString(5, user.getPassword());
			pstmt.setString(6, user.getRole());
			pstmt.setBoolean(7, user.getIsOneTimePass());
			pstmt.executeUpdate();
		}
	}

	// Creates a list of all users for use by admin
	public ObservableList<User> getAllUsers() throws SQLException {
		ObservableList<User> userList = FXCollections.observableArrayList();
		String query = "SELECT * FROM cse360users";

		try(PreparedStatement pstmt = connection.prepareStatement(query)) {
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				String firstName = rs.getString("firstName");
				String lastName = rs.getString("lastName");
				String email = rs.getString("email");
				String userName = rs.getString("userName");
				String role = rs.getString("role");
				userList.add(new User(firstName, lastName, userName, email, "", role));
			}

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return userList;
		}


	// Validates a user's login credentials.
	public boolean login(User user) throws SQLException {
		String query = "SELECT * FROM cse360users WHERE userName = ? AND password = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, user.getUserName());
			pstmt.setString(2, user.getPassword());
			try (ResultSet rs = pstmt.executeQuery()) {
				return rs.next();
			}
		}
	}
	
	// Checks if a user already exists in the database based on their userName.
	public boolean doesUserExist(String userName) {
	    String query = "SELECT COUNT(*) FROM cse360users WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        
	        pstmt.setString(1, userName);
	        ResultSet rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	            // If the count is greater than 0, the user exists
	            return rs.getInt(1) > 0;
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return false; // If an error occurs, assume user doesn't exist
	}
	
	// Retrieves the role of a user from the database using their UserName.
	public String getUserRole(String userName) {
	    String query = "SELECT role FROM cse360users WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, userName);
	        ResultSet rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	            return rs.getString("role"); // Return the role if user exists
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return null; // If no user exists or an error occurs
	}
	
	// Retrieves a full User object by username
	public User getUserByUserName(String userName) {
	    String query = "SELECT * FROM cse360users WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, userName);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            String firstName = rs.getString("firstName");
	            String lastName = rs.getString("lastName");
	            String email = rs.getString("email");
	            String password = rs.getString("password");
	            String role = rs.getString("role");
	            return new User(firstName, lastName, userName, email, password, role);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return null;
	}
	
	// Gets the reviewer request status for a user
	public String getReviewerRequestStatus(String userName) {
	    String query = "SELECT reviewerRequestStatus FROM cse360users WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, userName);
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            return rs.getString("reviewerRequestStatus");
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return null;
	}
	// Sets the reviewer request status for a user
	public void setReviewerRequestStatus(String userName, String status) {
	    String query = "UPDATE cse360users SET reviewerRequestStatus = ? WHERE userName = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, status);
	        pstmt.setString(2, userName);
	        pstmt.executeUpdate();
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
	
	// Gets all users who have requested reviewer access
	public List<User> getReviewerRequests() {
	    List<User> requests = new ArrayList<>();
	    String query = "SELECT * FROM cse360users WHERE reviewerRequestStatus = 'REQUESTED'";
	    try (PreparedStatement pstmt = connection.prepareStatement(query);
	         ResultSet rs = pstmt.executeQuery()) {
	        while (rs.next()) {
	            String firstName = rs.getString("firstName");
	            String lastName = rs.getString("lastName");
	            String userName = rs.getString("userName");
	            String email = rs.getString("email");
	            String password = rs.getString("password");
	            String role = rs.getString("role");

	            User user = new User(firstName, lastName, userName, email, password, role);
	            requests.add(user);
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return requests;
	}
	
	// Approves a reviewer request without overwriting existing roles
	public void approveReviewer(String userName) {
	    String query = "SELECT role FROM cse360users WHERE userName = ?";
	    try (PreparedStatement selectStmt = connection.prepareStatement(query)) {
	        selectStmt.setString(1, userName);
	        ResultSet rs = selectStmt.executeQuery();
	        if (rs.next()) {
	            String currentRole = rs.getString("role");
	            boolean hasReviewer = currentRole != null && currentRole.contains("Reviewer");
	            String updatedRole = hasReviewer ? currentRole : (currentRole == null || currentRole.isEmpty())
	                    ? "Reviewer"
	                    : currentRole + ",Reviewer";

	            String updateQuery = "UPDATE cse360users SET role = ?, reviewerRequestStatus = 'APPROVED' WHERE userName = ?";
	            try (PreparedStatement updateStmt = connection.prepareStatement(updateQuery)) {
	                updateStmt.setString(1, updatedRole);
	                updateStmt.setString(2, userName);
	                updateStmt.executeUpdate();
	            }
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}

	// Retrieves the one time password status of a user from the database using their UserName.
	public boolean getIsOneTimePass(String userName) {
		String query = "SELECT isOneTimePass FROM cse360users WHERE userName = ?";
		try(PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, userName);
			ResultSet rs = pstmt.executeQuery();

			if(rs.next()){
				return rs.getBoolean("isOneTimePass"); // Return the one time password status if user exists
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return false; // If no user exists or an error occurs
	}
	
	// set's a user's role
	public void setRole(String userName, String roles) {
		String query = "UPDATE cse360users SET role = ? WHERE userName = ? ";
		try(PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, roles);
			pstmt.setString(2, userName);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}		
	}
	
	// Sets a password as a One Time Password
	public void setIsOneTimePass(String userName, boolean status) {
		String query = "UPDATE cse360users SET isOneTimePass = ? WHERE userName = ? ";
		try(PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setBoolean(1, status);
			pstmt.setString(2, userName);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}		
	}
	
	// Updates user's password
	public void setUserPassword(String userName, String password) {
		String query = "UPDATE cse360users SET password = ? WHERE userName = ? ";
		try(PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, password);		
			pstmt.setString(2, userName);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}		
	}
	
	// Deletes user from system
	public boolean deleteUser(String userName) {
		String query = "DELETE FROM cse360users WHERE userName = ?";
		try(PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, userName);
			pstmt.executeUpdate();

		} catch (SQLException e) {
			e.printStackTrace();
		}
		return !doesUserExist(userName); // Returns false if the user still exists
	}
	
	// Generates a new invitation code (with expiration) and inserts it into the database.
	public String generateInvitationCode() {
	    String code = UUID.randomUUID().toString().substring(0, 4); // Generate a random 4-character code
	    LocalDateTime expiration = LocalDateTime.now().plusHours(12); // Expires 12 hours after generation
	    String query = "INSERT INTO InvitationCodes (code, expiration) VALUES (?, ?)";

	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        pstmt.setTimestamp(2, Timestamp.valueOf(expiration));
	        pstmt.executeUpdate();
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return code;
	}
	
	// Validates an invitation code to check if it is unused.
	public boolean validateInvitationCode(String code) {
	    String query = "SELECT * FROM InvitationCodes WHERE code = ? AND isUsed = FALSE AND expiration > ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        pstmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
	        ResultSet rs = pstmt.executeQuery();
	        if (rs.next()) {
	            // Mark the code as used
	            markInvitationCodeAsUsed(code);
	            return true;
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return false;
	}
	
	// Marks the invitation code as used in the database.
	private void markInvitationCodeAsUsed(String code) {
	    String query = "UPDATE InvitationCodes SET isUsed = TRUE WHERE code = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, code);
	        pstmt.executeUpdate();
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}
	
	// Creates a question and links it to the student who asked, while generating a question ID to be referenced
	public int createQuestion(String student, String title, String questionText) throws SQLException {
	    String query = "INSERT INTO questions (student, title, questionText) VALUES (?, ?, ?)";
	    try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
	        pstmt.setString(1, student);
	        pstmt.setString(2, title);
	        pstmt.setString(3, questionText);
	        pstmt.executeUpdate();
	        try (ResultSet keys = pstmt.getGeneratedKeys()) {
	            if (keys.next()) return keys.getInt(1);
	        }
	    }
	    throw new SQLException("Failed to create question (no generated key).");
	}
	
	// Updates the questions table with new question title and updates edited time to now
	public void updateQuestionTitle(int questionID, String student, String questionTitle) throws SQLException {
	    String query = "UPDATE questions SET title = ?, updatedAt = ? WHERE id = ? AND student = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query);) {
	    	Timestamp updatedAt = Timestamp.valueOf(LocalDateTime.now());
	        pstmt.setString(1, questionTitle);
	        pstmt.setTimestamp(2, updatedAt);
	        pstmt.setInt(3, questionID);
	        pstmt.setString(4, student);	
	        pstmt.executeUpdate();
	    	
	    }
	}
	
	// Updates the questions table with new question text and updates edited time to now
	public void updateQuestionText(int questionID, String student, String questionText) throws SQLException {
	    String query = "UPDATE questions SET questionText = ?, updatedAt = ? WHERE id = ? AND student = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query);) {
	    	Timestamp updatedAt = Timestamp.valueOf(LocalDateTime.now());
	        pstmt.setString(1, questionText);
	        pstmt.setTimestamp(2, updatedAt);
	        pstmt.setInt(3, questionID);
	        pstmt.setString(4, student);    
	        pstmt.executeUpdate();
	    	
	    }
	}
	
	// Retrieves question text from database using question ID as reference
	public String getQuestionText(int questionID) {
	    String query = "SELECT questionText FROM questions WHERE id = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setInt(1, questionID);
	        try (ResultSet rs = pstmt.executeQuery()) {
	        	if (rs.next()) {
	        		return rs.getString("questionText");
	        	}
	        }
	        	        
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return null; // If no question text exists or an error occurs
	}
	
	// Retrieves question title from database using question ID as reference
	public String getQuestionTitle(int questionID) {
	    String query = "SELECT title FROM questions WHERE id = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setInt(1, questionID);
	        try (ResultSet rs = pstmt.executeQuery()) {
	        	if (rs.next()) {
	        		return rs.getString("title");
	        	}
	        }
	        	        
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return null; // If no question title exists or an error occurs
	}
	
	// Retrieves question title from database using question ID as reference
		public String getAnswerAuthor(int answerID) {
		    String query = "SELECT student FROM answers WHERE id = ?";
		    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
		        pstmt.setInt(1, answerID);
		        try (ResultSet rs = pstmt.executeQuery()) {
		        	if (rs.next()) {
		        		return rs.getString("student");
		        	}
		        }
		        	        
		    } catch (SQLException e) {
		        e.printStackTrace();
		    }
		    return null; // If no question title exists or an error occurs
		}
		
	// Retrieves question title from database using question ID as reference
	public String getQuestionAsker(int questionID) {
	    String query = "SELECT student FROM questions WHERE id = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setInt(1, questionID);
	        try (ResultSet rs = pstmt.executeQuery()) {
	        	if (rs.next()) {
	        		return rs.getString("student");
	        	}
	        }
	        	        
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return null; // If no question title exists or an error occurs
	}
	
	public Questions loadUserQuestions(String user, String instructor) throws SQLException {
	    String query = "SELECT id, student, title, questionText, createdAt, updatedAt, isResolved FROM questions WHERE student = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	    	pstmt.setString(1, user);
	    	try (ResultSet rs = pstmt.executeQuery()) {
	    		Questions qs = new Questions();
		        while (rs.next()) {
		            int questionID = rs.getInt("id");
		            String student = rs.getString("student");
		            
		            int unseenCount = getUnseenAnswerCount(questionID, instructor);
		            
		            qs.add(new Question(
		                questionID,
		                rs.getString("title"),
		                rs.getString("questionText"),
		                student,
		                rs.getTimestamp("createdAt").toLocalDateTime(),
		                rs.getTimestamp("updatedAt").toLocalDateTime(),
		                rs.getBoolean("isResolved"),
		                unseenCount
		            ));
		        }
		    return qs;
	    	} 
	    }
	}
	
	// Pulls data from SQL database to populate Questions wrapper
	public Questions loadAllQuestions(String currentUser) throws SQLException {
	    String query = "SELECT id, student, title, questionText, createdAt, updatedAt, isResolved FROM questions";
	    try (PreparedStatement pstmt = connection.prepareStatement(query);
	         ResultSet rs = pstmt.executeQuery()) {

	        Questions qs = new Questions();
	        while (rs.next()) {
	            int questionID = rs.getInt("id");
	            String student = rs.getString("student");
	            
	            int unseenCount = getUnseenAnswerCount(questionID, currentUser);
	            
	            qs.add(new Question(
	                questionID,
	                rs.getString("title"),
	                rs.getString("questionText"),
	                student,
	                rs.getTimestamp("createdAt").toLocalDateTime(),
	                rs.getTimestamp("updatedAt").toLocalDateTime(),
	                rs.getBoolean("isResolved"),
	                unseenCount
	            ));
	        }
	        return qs;
	    }
	}
	
	public Questions loadSelectQuestions(String user) throws SQLException {
	    String query = "SELECT id, student, title, questionText, createdAt, updatedAt, isResolved FROM questions WHERE student = ?";
	    String currentUser = "";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	    	if(user == "defaultCase") {
	    		pstmt.setString(1, "*");
	    	}else {
	    		pstmt.setString(1, user);
	    	}
    		
    		ResultSet rs = pstmt.executeQuery(); {
	    }
	    		

	        Questions qs = new Questions();
	        while (rs.next()) {
	            int questionID = rs.getInt("id");
	            String student = rs.getString("student");
	            
	            int unseenCount = getUnseenAnswerCount(questionID, currentUser);
	            
	            qs.add(new Question(
	                questionID,
	                rs.getString("title"),
	                rs.getString("questionText"),
	                student,
	                rs.getTimestamp("createdAt").toLocalDateTime(),
	                rs.getTimestamp("updatedAt").toLocalDateTime(),
	                rs.getBoolean("isResolved"),
	                unseenCount
	            ));
	        }
	        return qs;
	    }
	}
	
	public int getUnseenAnswerCount(int questionID, String currentUser) throws SQLException {
	    String query = "SELECT COUNT(*) AS cnt FROM answers WHERE questionID = ? AND (seen = FALSE OR seen IS NULL) AND student != ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setInt(1, questionID);
	        pstmt.setString(2, currentUser);
	        try (ResultSet rs = pstmt.executeQuery()) {
	            if (rs.next()) {
	                int count = rs.getInt("cnt");
	                return count;
	            }
	        }
	    }
	    return 0;
	}
	
	// Pulls data from SQL database to populate Answers wrapper
	public Answers loadAllAnswers(int questionID) throws SQLException {
	    String query = "SELECT id, student, answerText, createdAt FROM answers WHERE questionID = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	    	
	    	pstmt.setInt(1, questionID);
	    	
	    	try (ResultSet rs = pstmt.executeQuery()) {
	    		Answers al = new Answers();
		        while (rs.next()) {
		        	al.add(new Answer(
		        			rs.getInt("id"),
		        			questionID,
		        			rs.getString("student"),
		        			rs.getString("answerText"),
		        			rs.getTimestamp("createdAt").toLocalDateTime()
		            ));
	    	}
	        return al;
	    	}
	    }
	}
	
	// Pulls data from SQL database to populate Answers wrapper
	public Answers loadSelectAnswers(String user) throws SQLException {
	    String query;
	    
	    if("defaultCase".equals(user)) {
    		query = "SELECT id, questionID, student, answerText, createdAt FROM answers";
    	}else {
    		query = "SELECT id, questionID, student, answerText, createdAt FROM answers WHERE student = ?";
    	}
	    
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	    	if (!"defaultCase".equals(user)) {
	            pstmt.setString(1, user);
	        }
	    	
	    	try (ResultSet rs = pstmt.executeQuery()) {
	    		Answers al = new Answers();
		        while (rs.next()) {
		        	al.add(new Answer(
		        			rs.getInt("id"),
		        			rs.getInt("questionID"),
		        			rs.getString("student"),
		        			rs.getString("answerText"),
		        			rs.getTimestamp("createdAt").toLocalDateTime()
		            ));
	    	}
	        return al;
	    	}
	    }
	}
	
	// checks if Question exists in database as validation before updating a question
	public boolean doesQuestionExist(int questionID) {
	    String query = "SELECT COUNT(*) FROM questions WHERE id = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        
	        pstmt.setInt(1, questionID);
	        ResultSet rs = pstmt.executeQuery();
	        
	        if (rs.next()) {
	            // If the count is greater than 0, the question exists
	            return rs.getInt(1) > 0;
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return false; // If an error occurs, assume user doesn't exist
	}
	
	public boolean ifResolved (int questionID) throws SQLException {
		String query = "Select isResolved FROM questions Where id = ?";
	    try	(PreparedStatement pstmt = connection.prepareStatement(query)){
	    	pstmt.setInt(1, questionID);
	    	try (ResultSet result = pstmt.executeQuery()) {
	    		if (result.next()) {
	    			return result.getBoolean("isResolved");
	    		}
		    } catch (SQLException e) {
		        e.printStackTrace();
		    }
	    }
	    catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return false;
		
	}
	
	// Marks question as resolved if student updating question matches student who posted question
	public void markResolved (int questionID, int answerID) throws SQLException {
		String query = "UPDATE questions SET isResolved = TRUE, resolvedBy = ? WHERE id = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	    	pstmt.setInt(1, answerID);
	        pstmt.setInt(2, questionID);
	        //pstmt.setString(2, student);
	        pstmt.executeUpdate();
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	}

	
	// Creates an answer, links it to a question using a unique questionID as well as student who answered
	public int addAnswer(int questionId, String student, String answerText) throws SQLException {
	    String query = "INSERT INTO answers (questionID, student, answerText) VALUES (?, ?, ?)";
	    try (PreparedStatement pstmt = connection.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
	        pstmt.setInt(1, questionId);
	        pstmt.setString(2, student);
	        pstmt.setString(3, answerText);
	        pstmt.executeUpdate();
	        try (ResultSet keys = pstmt.getGeneratedKeys()) {
	            if (keys.next()) return keys.getInt(1);
	        }
	    }
	    throw new SQLException("Failed to add answer (no generated key).");
	}
	
	public String getAnswerText(int questionID) {
	    String query = "SELECT resolvedBy FROM questions WHERE id = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setInt(1, questionID);
	        try (ResultSet result = pstmt.executeQuery()) {
	        	if (result.next()) {
	        		int answerID = result.getInt("resolvedBy");
	        		String query2 = "SELECT answerText FROM answers WHERE id = ?";
	        		try (PreparedStatement pstmt2 = connection.prepareStatement(query2)) {
	        			pstmt2.setInt(1, answerID);
		        		try (ResultSet answerResult = pstmt2.executeQuery()) {
		    	        	if (answerResult.next()) {
		    	        		String answerText = answerResult.getString("answerText");
		    	        		return answerText;
		    	        	}
		    	        }
	        		}
	        		
	        	}
	        }
	        
	        	        
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return null; // If no answer text exists or an error occurs
	}
	
	public boolean doesAnswerExist(int answerID) {
	    String query = "SELECT COUNT(*) FROM answers WHERE id = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        
	        pstmt.setInt(1, answerID);
	        ResultSet result = pstmt.executeQuery();
	        
	        if (result.next()) {
	            // If the count is greater than 0, the question exists
	            return result.getInt(1) > 0;
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return false; // If an error occurs, assume answer doesn't exist
	}
	
	public boolean doesAnswerMatchQuestion(int answerID, int questionID) {
	    String query = "SELECT COUNT(*) FROM answers WHERE id = ? AND questionID = ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        
	        pstmt.setInt(1, answerID);
	        pstmt.setInt(2, questionID);
	        ResultSet result = pstmt.executeQuery();
	        
	        if (result.next()) {
	            // If the count is greater than 0, the answer exists for this question
	            return result.getInt(1) > 0;
	        }
	    } catch (SQLException e) {
	        e.printStackTrace();
	    }
	    return false; // If an error occurs, assume answer doesn't exist
	}
	
	public void markAnswersAsSeen(int questionID, String currentUser) throws SQLException {
	    String query = "UPDATE answers SET seen = TRUE WHERE questionID = ? AND student != ?";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setInt(1, questionID);
	        pstmt.setString(2, currentUser);
	        pstmt.executeUpdate();
	    }
	}

	public void addMessage(String userFrom, String userTo, String messageBody,
			   int replyToID, int questionID, int reviewID, boolean seen) throws SQLException {
		String query = "INSERT INTO Messages (userFrom, userTo, message, "
			+ "replyToID, questionID, reviewID, seen) VALUES (?, ?, ?, ?, ?, ?, ?)";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
		pstmt.setString(1, userFrom);
		pstmt.setString(2, userTo);
		pstmt.setString(3, messageBody);
		pstmt.setInt(4, replyToID);
		pstmt.setInt(5, questionID);
		pstmt.setInt(6, reviewID);
		pstmt.setBoolean(7, seen);
		pstmt.executeUpdate();
		} catch (SQLException e) {
			e.printStackTrace();
		}
	}

	public String getUserFrom(int messageID) {
	String query = "SELECT userFrom FROM Messages WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
		pstmt.setInt(1, messageID);
		try (ResultSet rs = pstmt.executeQuery()) {
			if (rs.next()) {
				return rs.getString("userFrom");
			}
		}
			        
		} catch (SQLException e) {
			e.printStackTrace();
		}
	return null; // If no question title exists or an error occurs
	}

	public String getMessageBody(int messageID) {
	String query = "SELECT message FROM Messages WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setInt(1, messageID);
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return rs.getString("message");
				}
			}
				        
		} catch (SQLException e) {
			e.printStackTrace();
		}
	return null; // If no question title exists or an error occurs
	}

	public void markSeen(int messageID) {
		String query = "UPDATE Messages SET seen = TRUE WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)){
			pstmt.setInt(1, messageID);
			pstmt.executeUpdate();
		} catch (SQLException e) {
		e.printStackTrace();
		}
	}

	public int getMessageQuestionID(int messageID) {
		String query = "SELECT questionID FROM Messages WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setInt(1, messageID);
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("questionID");
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	return -1; // If no question title exists or an error occurs
	}

	public int getMessageReviewID(int messageID) {
		String query = "SELECT reviewID FROM Messages WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setInt(1, messageID);
			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return rs.getInt("reviewID");
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	return -1; // If no question title exists or an error occurs
	}
	
	public boolean validMessageID(int messageID) {
		String query = "SELECT COUNT(*) FROM Messages WHERE id = ?";
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			
			pstmt.setInt(1, messageID);
			ResultSet rs = pstmt.executeQuery();
			
			if (rs.next()) {
			 // If the count is greater than 0, the user exists
			 return rs.getInt(1) > 0;
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}
	return false; // If an error occurs, assume user doesn't exist
	}

	// Creates a list of all messages for use by current user
	public ObservableList<Message> getAllMessages(String userName) throws SQLException {
		ObservableList<Message> messageList = FXCollections.observableArrayList();
		String query = "SELECT * FROM Messages WHERE userFrom = ? OR userTo = ?";
		try(PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, userName);
			pstmt.setString(2, userName);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				int id = rs.getInt("id");
				String userTo = rs.getString("userTo");
				String userFrom = rs.getString("userFrom");
				Timestamp timeSent = rs.getTimestamp("createdAt");
				int replyToID = rs.getInt("replyToID");
				int questionID = rs.getInt("questionID");
				int reviewID = rs.getInt("reviewID");
				boolean seen = rs.getBoolean("seen");
				messageList.add(new Message(id, userTo, userFrom, timeSent, replyToID, questionID, reviewID, seen));
			}
		
		} catch (SQLException e) {
			e.printStackTrace();
		}
			return messageList;
	}
	
	
	public void closeConnection() {
		try{ 
			if(statement!=null) statement.close(); 
		} catch(SQLException se2) { 
			se2.printStackTrace();
		} 
		try { 
			if(connection!=null) connection.close(); 
		} catch(SQLException se){ 
			se.printStackTrace(); 
		} 
	}
	

	public Connection getConnection() {
	    // We already keep a field `connection` that connectToDatabase() sets.
	    return this.connection;
	}

	public void ensureIndexes() {
	    // Safe to call multiple times; H2 supports IF NOT EXISTS.
	    try (Statement st = connection != null ? connection.createStatement() : null) {
	        if (st != null) {
	        	st.execute("CREATE INDEX IF NOT EXISTS IDX_Q_TITLE ON QUESTIONS(TITLE)");
	        	st.execute("CREATE INDEX IF NOT EXISTS IDX_Q_BODY  ON QUESTIONS(BODY)");
	        	st.execute("CREATE INDEX IF NOT EXISTS IDX_A_BODY  ON ANSWERS(BODY)");
	        	//sort/join helpers
	            st.execute("CREATE INDEX IF NOT EXISTS IDX_Q_CREATED ON QUESTIONS(CREATED_AT)");
	            st.execute("CREATE INDEX IF NOT EXISTS IDX_A_QID     ON ANSWERS(QUESTION_ID)");
	        
	        }
	    } catch (SQLException ignore) {
	        // Minimal behavior: don't fail build if index creation isn’t possible
	    }
	}

	//Task 2: Live “Related Questions” for StudentHomePage (title/questionText LIKE).
	//DatabaseHelper.java
	public java.util.List<application.StudentHomePage.RelatedRow>
	searchRelatedQuestions(String query) throws java.sql.SQLException {
	    ensureIndexes(); // safe to call multiple times
	
	    String q = (query == null) ? "" : query.trim();
	    if (q.isEmpty()) return java.util.Collections.emptyList();
	
	    final String sql = """
	        SELECT DISTINCT q.id, q.title, q.questionText, q.student, q.createdAt
	        FROM QUESTIONS q
	        LEFT JOIN ANSWERS a ON a.questionID = q.id
	        WHERE LOWER(q.title) LIKE ?
	           OR LOWER(q.questionText)  LIKE ?
	           OR LOWER(a.answerText)  LIKE ?
	        ORDER BY q.createdAt DESC
	        LIMIT 50
	    """;
	
	    java.util.ArrayList<application.StudentHomePage.RelatedRow> out = new java.util.ArrayList<>();
	    java.sql.Connection c = getConnection();
	
	    try (java.sql.PreparedStatement ps = c.prepareStatement(sql)) {
	        String like = "%" + q.toLowerCase(java.util.Locale.ROOT) + "%";
	        ps.setString(1, like);
	        ps.setString(2, like);
	        ps.setString(3, like);
	
	        try (java.sql.ResultSet rs = ps.executeQuery()) {
	            while (rs.next()) {
	                int id = rs.getInt("ID");
	                String title = rs.getString("title");
	                String body  = rs.getString("questionText");
	                String author = rs.getString("student");
	
	                java.sql.Timestamp ts = rs.getTimestamp("createdAt");
	                long createdAtEpoch = (ts == null ? 0L : ts.getTime());
	
	                String preview = (body == null) ? "" :
	                        (body.length() > 120 ? body.substring(0, 120) + "…" : body);
	
	                out.add(new application.StudentHomePage.RelatedRow(
	                    id, title, preview, author, createdAtEpoch
	                ));
	            }
	        }
	    }
	    return out;
	}

	public ObservableList<Review> loadReviewerReviews(String reviewer) throws SQLException {
        ObservableList<Review> reviews = FXCollections.observableArrayList();
        String query = "SELECT r.id, r.reviewer, r.targetType, r.questionID, r.answerID, r.body, r.updatedAt, r.countMsgRelated,"
                + "q.title AS questionTitle, a.answerText, a.questionID AS answerQuestionID "
                + "FROM reviews r "
                + "LEFT JOIN questions q ON r.questionID = q.id "
                + "LEFT JOIN answers a ON r.answerID = a.id "
                + "WHERE r.reviewer = ? "
                + "ORDER BY r.updatedAt DESC, r.id DESC";
        if("defaultCase".equals(reviewer)) {
        	query = "SELECT r.id, r.reviewer, r.targetType, r.questionID, r.answerID, r.body, r.updatedAt, r.countMsgRelated,"
                    + "q.title AS questionTitle, a.answerText, a.questionID AS answerQuestionID "
                    + "FROM reviews r "
                    + "LEFT JOIN questions q ON r.questionID = q.id "
                    + "LEFT JOIN answers a ON r.answerID = a.id "
                    + "ORDER BY r.updatedAt DESC, r.id DESC";
        }
        
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
        	if(!"defaultCase".equals(reviewer)) {
        		pstmt.setString(1, reviewer);
        	}
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                	int id = rs.getInt("id");
                    reviews.add(new Review(
                            id,
                            rs.getString("reviewer"),
                            rs.getString("targetType"),
                            (Integer) rs.getObject("questionID"),
                            (Integer) rs.getObject("answerID"),
                            (Integer) rs.getObject("answerQuestionID"),
                            rs.getString("questionTitle"),
                            rs.getString("answerText"),
                            rs.getString("body"),
                            rs.getTimestamp("updatedAt") == null ? null : rs.getTimestamp("updatedAt").toLocalDateTime(),
                            		countRelatedMessages(id)
                    		));
                }
            }
        }
        return reviews;
    }
	
	public void createQuestionReview(String reviewer, int questionID, String body, Integer countMsgRelated) throws SQLException {
        String query = "INSERT INTO reviews (reviewer, targetType, questionID, body, countMsgRelated) VALUES (?, 'Question', ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, reviewer);
            pstmt.setInt(2, questionID);
            pstmt.setString(3, body);
            pstmt.setInt(4, countMsgRelated);
            pstmt.executeUpdate();
        }
    }

    public void createAnswerReview(String reviewer, int answerID, String body, Integer countMsgRelated) throws SQLException {
        String query = "INSERT INTO reviews (reviewer, targetType, answerID, body, countMsgRelated) VALUES (?, 'Answer', ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, reviewer);
            pstmt.setInt(2, answerID);
            pstmt.setString(3, body);
            pstmt.setInt(4, countMsgRelated);
            pstmt.executeUpdate();
        }
    }

    public void updateReview(int reviewID, String reviewer, String body, Integer countMsgRelated) throws SQLException {
        String query = "UPDATE reviews SET body = ?, updatedAt = ?, countMsgReleated = ? WHERE id = ? AND reviewer = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setString(1, body);
            pstmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setInt(3, reviewID);
            pstmt.setInt(4, countMsgRelated);
            pstmt.setString(5, reviewer);
            pstmt.executeUpdate();
        }
    }

    public void deleteReview(int reviewID, String reviewer) throws SQLException {
        String query = "DELETE FROM reviews WHERE id = ? AND reviewer = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(query)) {
            pstmt.setInt(1, reviewID);
            pstmt.setString(2, reviewer);
            pstmt.executeUpdate();
        }
    }
    
	// Checks if the private_messages table exists in the database
	public boolean doesPrivateMessagesTableExist() throws SQLException {
	    String query = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'Messages'";
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        ResultSet rs = pstmt.executeQuery();
	        return rs.next() && rs.getInt(1) > 0;
	    }
	}

	// Returns the number of unread private messages for a given question
	public int countUnreadMessagesForQuestion(int questionId, String recipientEmail) throws SQLException {
		String query = "SELECT COUNT(*) FROM Messages WHERE questionID = ? AND userTo = ? AND seen = FALSE";
		System.out.println("Connection is null? " + (connection == null));
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
		    pstmt.setInt(1, questionId);
		    pstmt.setString(2, recipientEmail);
		    ResultSet rs = pstmt.executeQuery();
		    if (rs.next()) {
		        return rs.getInt(1);
		    }
		}
	return 0;
	}

	public void setReviewer(String student, String reviewer, boolean trusted, int rating) throws SQLException {
	    String query = "MERGE INTO reviewers (student, reviewer, trusted, rating) VALUES (?, ?, ?, ?)";
	    
	    try (PreparedStatement pstmt = connection.prepareStatement(query)) {
	        pstmt.setString(1, student);
	        pstmt.setString(2, reviewer);
	        pstmt.setBoolean(3, trusted);
	        pstmt.setInt(4, rating);
	        pstmt.executeUpdate();
	    }
	}
	
	public int getReviewRating(String student, String reviewer) throws SQLException {
		String query = "SELECT rating FROM reviewers WHERE student = ? AND reviewer = ?";
		int rating = 3;
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, student);
			pstmt.setString(2, reviewer);
			ResultSet rs = pstmt.executeQuery();
		    if (rs.next()) {
		    	rating = rs.getInt("rating");
		    }
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return rating;
	}

	public boolean getReviewTrust(String student, String reviewer) throws SQLException {
		String query = "SELECT trusted FROM reviewers WHERE student = ? AND reviewer = ?";
		boolean trusted = false;
		try (PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setString(1, student);
			pstmt.setString(2, reviewer);
			ResultSet rs = pstmt.executeQuery();
		    if (rs.next()) {
		    	trusted = rs.getBoolean("trusted");
		    }
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return trusted;
	}
	
	// Creates a list of all trusted reviews for a given Answer ID and student for a weight
	public ObservableList<Review> getAllTrustedReviews(int answerID, String student, int weight) throws SQLException {
		ObservableList<Review> reviewList = FXCollections.observableArrayList();
		String query = "SELECT * FROM reviews WHERE answerId = ?";
		try(PreparedStatement pstmt = connection.prepareStatement(query)) {
			pstmt.setInt(1, answerID);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
				  int id = rs.getInt("id");
				  String reviewer = rs.getString("reviewer");	                  
                  Integer questionId = rs.getInt("questionId");
                  Integer answerId = rs.getInt("answerId");
                  String body = rs.getString("body");
                  LocalDateTime updatedAt = rs.getTimestamp("updatedAt").toLocalDateTime();
                  Integer countMsgRelated = rs.getInt("countMsgRelated");
                  if(getReviewTrust(student, reviewer) &&
                		  getReviewRating(student, reviewer) == weight)
                		  {reviewList.add(new Review(id, reviewer, 
                		  questionId, answerId, body, updatedAt, countMsgRelated));}
			}
		
		} catch (SQLException e) {
			e.printStackTrace();
		}
			return reviewList;
	}
	// Creates a list of all reviews for a given Answer ID above a lowBound
			public ObservableList<Review> getUntrustedReviews(int answerID, String student, int weight) throws SQLException {
				ObservableList<Review> reviewList = FXCollections.observableArrayList();
				String query = "SELECT * FROM reviews WHERE answerId = ?";
				try(PreparedStatement pstmt = connection.prepareStatement(query)) {
					pstmt.setInt(1, answerID);
					ResultSet rs = pstmt.executeQuery();
					while (rs.next()) {
						  int id = rs.getInt("id");
						  String reviewer = rs.getString("reviewer");	                  
		                  Integer questionId = rs.getInt("questionId");
		                  Integer answerId = rs.getInt("answerId");
		                  String body = rs.getString("body");
		                  LocalDateTime updatedAt = rs.getTimestamp("updatedAt").toLocalDateTime();
		                  if(!getReviewTrust(student, reviewer) &&
                				  getReviewRating(student, reviewer) == weight) {reviewList.add(new Review(id, reviewer, 
		                		  questionId, answerId, body, updatedAt, 
		                		  countRelatedMessages(id)));}
					}
				
				} catch (SQLException e) {
					e.printStackTrace();
				}
					return reviewList;
			}
			
			public int countRelatedMessages(int reviewId) throws SQLException {
				String query = "SELECT COUNT(*) AS cnt FROM Messages WHERE reviewID = ?";
				System.out.println("Connection is null? " + (connection == null));
				try (PreparedStatement pstmt = connection.prepareStatement(query)) {
				    pstmt.setInt(1, reviewId);
				    ResultSet rs = pstmt.executeQuery();					    
				    if (rs.next()) {
		                int count = rs.getInt("cnt");
		                return count;
				    }
				}
			return 0;
			}
}
	

