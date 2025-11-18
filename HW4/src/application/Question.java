package application;

import java.sql.SQLException;
import java.time.LocalDateTime;

import databasePart1.DatabaseHelper;

/**
 * Represents a question submitted by a student.
 * <p>
 * A Question includes metadata such as title, body text, author, timestamps,
 * resolution status, unseen answer count, and unread message badge.
 * It can be created directly or reconstructed from database records.
 */
public class Question {

	private int questionID;						// This holds a unique identifier for the question from the database
	private final String title;					// This holds the title of the question
	private final String text;					// This holds the question itself
	private final String student;				// This holds the userName of the student asking the question
	private final LocalDateTime createdAt; 		// This holds the time the question is created for sorting purposes
	private LocalDateTime updatedAt; 			// This holds the time the question is updated
	private boolean resolved;					// This holds the flag to indicate if the question is resolved
	private int unseenAnswerCount;				// This holds the count of unseen answers
	private String unreadMessageBadge = "";		// This holds the badge text, e.g. '3 unread' or 'None'

	/**
	 * Constructs a new Question and inserts it into the database.
	 *
	 * @param databaseHelper the helper used to store the question
	 * @param title the title of the question
	 * @param text the body of the question
	 * @param student the username of the student asking the question
	 * @param current the current session (not used directly here)
	 */
	public Question(DatabaseHelper databaseHelper, String title, String text, String student, Session current) {
		this.student = student;
		this.title = title;
		this.text = text;
		this.createdAt = LocalDateTime.now();
		this.resolved = false;
		this.unseenAnswerCount = 0;

		try {
			this.questionID = databaseHelper.createQuestion(student, title, text);
        	System.out.println("Question added to database.");        	
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
	}

	/**
	 * Constructs a Question from existing data (used for loading from database).
	 *
	 * @param id the question ID
	 * @param title the title of the question
	 * @param text the body of the question
	 * @param student the username of the student who asked it
	 * @param dateTime the creation timestamp
	 * @param updatedTime the last updated timestamp
	 * @param resolved whether the question is marked as resolved
	 * @param unseenCount the number of unseen answers
	 */
	public Question(int id, String title, String text, String student, LocalDateTime dateTime, LocalDateTime updatedTime, boolean resolved, int unseenCount) {
		this.questionID = id;
		this.student = student;
		this.title = title;
		this.text = text;
		this.createdAt = dateTime;
		this.updatedAt = updatedTime;
		this.resolved = resolved;
		this.unseenAnswerCount = unseenCount;
	}

	/**
	 * Updates the unread message badge for this question based on unread private messages.
	 *
	 * @param db the database helper used to query unread message count
	 * @param recipientEmail the email or username of the recipient
	 */
	public void updateUnreadMessageBadge(DatabaseHelper db, String recipientEmail) {
	    try {
	        // Count unread messages for this question and recipient
	        int count = db.countUnreadMessagesForQuestion(this.questionID, recipientEmail);
	        if (count > 0) {
	            this.unreadMessageBadge = count + " unread";
	        } else {
	            this.unreadMessageBadge = "None";
	        }
	    } catch (SQLException e) {
	        this.unreadMessageBadge = "Error";
	        e.printStackTrace();
	    }
	}

	/** @return the unique ID of the question */
	public int getQuestionID() {
		return questionID;
	}

	/** @return the username of the student who asked the question */
	public String getStudent() {
		return student;
	}

	/** @return the title of the question */
	public String getTitle() {
		return title;
	}

	/** @return the body text of the question */
	public String getQuestion() {
		return text;
	}

	/** @return the timestamp when the question was created */
	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	/** @return the timestamp when the question was last updated */
	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	/** @return true if the question is resolved, false otherwise */
	public boolean getIsResolved() {
		return resolved;
	}

	/** @return the number of unseen answers for this question */
	public int getUnseenAnswerCount() {
		return unseenAnswerCount;
	}

	/** @return the unread message badge text (e.g., "3 unread", "None") */
	public String getUnreadMessageBadge() {
		return unreadMessageBadge;
	}
}
