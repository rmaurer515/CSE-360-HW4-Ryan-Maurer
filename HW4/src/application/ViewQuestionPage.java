package application;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;
import java.sql.SQLException;
import databasePart1.*;

/**
 * The ViewQuestionPage class displays detailed information about a specific question.
 * <p>
 * It shows the question title, body, author, and any resolved answer. It also lists all submitted answers
 * and allows the user to interact with the question depending on their role.
 */
public class ViewQuestionPage {

    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /** Current session representing the logged-in user. */
    private Session current;

    /** ID of the question being viewed. */
    private int questionID;

    /** Table view for displaying answers. */
    AnswersTableView tableView = new AnswersTableView();

    /** Wrapper for managing answer data. */
    Answers answerList = new Answers();

    /** Holds any error messages to display. */
    private String err = "";

    /** Username of the person who asked the question. */
    private String asker = "";

    /** Indicates whether the question has been marked as resolved. */
    private boolean isResolved;

    /** Text of the resolved answer, if applicable. */
    private String answerText = "";

    /**
     * Constructs the ViewQuestionPage with the given question ID and resolution status.
     *
     * @param databaseHelper the helper used to retrieve question and answer data
     * @param current the current session representing the logged-in user
     * @param id the ID of the question to display
     * @param isResolved whether the question has been marked as resolved
     */
    public ViewQuestionPage(DatabaseHelper databaseHelper, Session current, int id, boolean isResolved) {
        this.databaseHelper = databaseHelper;
        this.current = current;
        this.questionID = id;
        this.isResolved = isResolved;
        this.asker = databaseHelper.getQuestionAsker(questionID).trim();
    }

    /**
     * Displays the question view interface on the given stage.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>Question title, body, and author</li>
     *   <li>Resolved answer if available</li>
     *   <li>A table of all submitted answers</li>
     *   <li>Error feedback for database issues</li>
     * </ul>
     *
     * @param primaryStage the main window where the page will be shown
     */

    public void show(Stage primaryStage) {
    	try {
            databaseHelper.markAnswersAsSeen(questionID, current.getSessionUserName());
        } catch (SQLException e) {
            e.printStackTrace();
        }
    	
    	String questionText = databaseHelper.getQuestionText(questionID);
    	String questionTitle = databaseHelper.getQuestionTitle(questionID);
    	
    	// States the title of the question
    	Label questionHeader = new Label(questionTitle); ;
    	questionHeader.setStyle("-fx-font-size: 20px; -fx-font-style: italic; -fx-alignment: center;");
    	
    	// Identifies the user who asked the question
    	Label questionAsker = new Label("This question asked by: " + asker); ;
    	questionAsker.setStyle("-fx-font-size: 16px; -fx-font-style: italic; -fx-alignment: center;");
    	
    	// Posts the question Text to be read, and enables wrapping in case text is longer
    	Label question = new Label(questionText); ;
    	question.setStyle("-fx-font-size: 14px; -fx-font-style: italic; -fx-alignment: center;");
    	question.setWrapText(true);
    	question.setMaxWidth(600);
    	
    	Label answerHeader = new Label(); ;
    	question.setStyle("-fx-font-size: 18px; -fx-font-style: italic; -fx-alignment: center;");
    	question.setWrapText(true);
    	question.setMaxWidth(600);
    	
    	// Label used to display answer text if applicable
    	Label answer = new Label(); ;
    	question.setStyle("-fx-font-size: 16px; -fx-font-style: italic; -fx-alignment: center;");
    	question.setWrapText(true);
    	question.setMaxWidth(600);

    	// Detects if answer is resolved and populates the answer into the answer label
    	if (isResolved) {
    		this.answerText = databaseHelper.getAnswerText(questionID);
    		answerHeader.setText("*****" + asker + " has indicated the below answer resolved their question*****\n");
    		answer.setText(answerText);
    	}
    	
    	// Error label captures error messages to display to user.
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");
    	
    	
    	// Creates a list needed for tableview displaying and stores all Answers using the Answers
    	// class as a wrapper

		ObservableList<Answer> allAnswers = FXCollections.observableArrayList();
		try {
			answerList = databaseHelper.loadAllAnswers(questionID);
			allAnswers.setAll(answerList.allNewestFirst());
		} catch (SQLException e) {
			e.printStackTrace();
		}
		tableView.setItems(allAnswers);
		tableView.setPrefHeight(300.0);

		TextField answerTarget = new TextField();
		answerTarget.setPromptText("Enter answer number");
		answerTarget.setMaxWidth(250);
		
    	// Input field for Question Title
    	TextField newQuestionTitle = new TextField();
    	newQuestionTitle.setPromptText("Enter New Question Title");
    	newQuestionTitle.setMaxWidth(250);
    	
        // Input field for Question Text
        TextField askQuestion = new TextField();
        askQuestion.setPromptText("Enter New Question Text");
        askQuestion.setMaxWidth(250);

        // Input field for Answer Text
        TextField enterAnswer = new TextField();
        enterAnswer.setPromptText("Enter New Answer");
        enterAnswer.setMaxWidth(250);
        
        // Button used to update Question Title if user matches the userName matches the poster
        Button submitTitle = new Button("Update Title");
        submitTitle.setOnAction(a -> {
           	String title = newQuestionTitle.getText();
	    	String student = current.getSessionUserName();
	    	
	    	// Input Validator to ensure no illegal characters are used that could negatively
	    	// impact the SQL database
	    	err = InputTextEvaluator.evaluateInput(title);
	    	if(err == "") {
	    		try {
		    		databaseHelper.updateQuestionTitle(questionID, student, title);
		    	} catch (SQLException e) {
					e.printStackTrace();
				}
	    		String role = current.getSessionRoles();
	        	try {
	        		switch (role) {
	            	case "Student " -> new StudentHomePage(databaseHelper).show(primaryStage, current);
	            	case "Reviewer " -> new ReviewerHomePage(databaseHelper).show(primaryStage, current);
	            	case "Instructor " -> new InstructorHomePage(databaseHelper).show(primaryStage, current);
	            	case "Staff " -> new StaffHomePage(databaseHelper).show(primaryStage, current);
	            	case "Admin " -> new AdminHomePage(databaseHelper).show(primaryStage, current);
	            	}
	            } catch (SQLException e) {
	                e.printStackTrace();
	            }
	    	} else {
	    		// Displays message that error exists in Title text
	    		errorLabel.setText(err + " in Title Text");
	    	}
	    	
	    	
        });
        
        // Button used to update Question Text if user matches the userName matches the poster
        Button submitQuestion = new Button("Update Question Text");
        submitQuestion.setOnAction(a -> {
	    	String text = askQuestion.getText();
	    	String student = current.getSessionUserName();
	    	
	    	// Input Validator to ensure no illegal characters are used that could negatively
	    	// impact the SQL database
	    	err = InputTextEvaluator.evaluateInput(text);
	    	if(err == "") {
	    		try {
		    		databaseHelper.updateQuestionText(questionID, student, text);
		    	} catch (SQLException e) {
					e.printStackTrace();
				}
	    		String role = current.getSessionRoles();
	        	try {
	        		switch (role) {
	            	case "Student " -> new StudentHomePage(databaseHelper).show(primaryStage, current);
	            	case "Reviewer " -> new ReviewerHomePage(databaseHelper).show(primaryStage, current);
	            	case "Instructor " -> new InstructorHomePage(databaseHelper).show(primaryStage, current);
	            	case "Staff " -> new StaffHomePage(databaseHelper).show(primaryStage, current);
	            	case "Admin " -> new AdminHomePage(databaseHelper).show(primaryStage, current);
	            	}
	            } catch (SQLException e) {
	                e.printStackTrace();
	            }
	    	} else {
	    		// Displays message that error exists in Question text
	    		errorLabel.setText(err + " in Question Text");
	    	}
	    	
	     });
        
        // Button used to submit a potential Answer
        Button submitAnswer = new Button("Submit Answer");
        submitAnswer.setOnAction(a -> {
	    	String text = enterAnswer.getText();
	    	String student = current.getSessionUserName();
	    	
	    	// Input Validator to ensure no illegal characters are used that could negatively
	    	// impact the SQL database
	    	err = InputTextEvaluator.evaluateInput(text);
	    	if(err == "") {
	    		try {
		    		databaseHelper.addAnswer(questionID, student, text);
		    	} catch (SQLException e) {
					e.printStackTrace();
				}
	    		String role = current.getSessionRoles();
	        	try {
	        		switch (role) {
	            	case "Student " -> new StudentHomePage(databaseHelper).show(primaryStage, current);
	            	case "Reviewer " -> new ReviewerHomePage(databaseHelper).show(primaryStage, current);
	            	case "Instructor " -> new InstructorHomePage(databaseHelper).show(primaryStage, current);
	            	case "Staff " -> new StaffHomePage(databaseHelper).show(primaryStage, current);
	            	case "Admin " -> new AdminHomePage(databaseHelper).show(primaryStage, current);
	            	}
	            } catch (SQLException e) {
	                e.printStackTrace();
	            }
	    	} else {
	    		// Displays message that error exists in Answer text
	    		errorLabel.setText(err + " in Answer");
	    	}
	    	
	    	
	     });
        
        Button openReviews = new Button("Open Reviews");
        openReviews.setOnAction(a -> {
        	String roughAnswerID = answerTarget.getText();
        	if(validSelectFormat(roughAnswerID)) {
        		int answerID = Integer.parseInt(roughAnswerID);
        			if(databaseHelper.doesAnswerExist(answerID)) {
        				try {
							new ViewReviewsPage(databaseHelper).show(primaryStage, current, answerID, questionID);
						} catch (SQLException e) {
							e.printStackTrace();
						}
        			}
        		
        	}
        	else {
        		errorLabel.setText("Invalid Answer ID format");
        	}
        			
        	
        	});
        
    	TextField resolvedBy = new TextField();
    	resolvedBy.setPromptText("Enter Answer ID");
    	resolvedBy.setMaxWidth(250);
        
        Button resolvedButton = new Button("Mark Resolved");
        resolvedButton.setOnAction(a -> {
        	//databaseHelper.markResolved(questionID);
        	//new StudentHomePage(databaseHelper).show(primaryStage, current);
        	String answerID = resolvedBy.getText().trim();
    		String err = InputTextEvaluator.evaluateInput(answerID);
    			if(err == "") {
    				if(answerID.matches("\\d+")) {								// Checks to see if entered Question ID is a numerical number
    					int matchesID = Integer.parseInt(answerID);
    					if(databaseHelper.doesAnswerExist(matchesID)) {
    						try {
    							if(databaseHelper.doesAnswerMatchQuestion(matchesID, questionID)) {
        								databaseHelper.markResolved(questionID, matchesID);
            							new ViewQuestionPage(databaseHelper, current, questionID, true).show(primaryStage);
    							}

    				    	} catch (SQLException e) {
    							e.printStackTrace();
    						}
    						
    		   		 	}else {
    		   		 		errorLabel.setText("Please enter valid Answer ID");
    		   		 	}
    					
    				}else {
    					errorLabel.setText("Please enter only a number for Answer ID");  
    				}
    			}else {
    				errorLabel.setText(err);
    			}
        	});
        
        // Button to return to home page.
        Button backButton = new Button("Back");
        backButton.setOnAction(a -> {
        	String role = current.getSessionRoles();
        	try {
        		switch (role) {
            	case "Student " -> new StudentHomePage(databaseHelper).show(primaryStage, current);
            	case "Reviewer " -> new ReviewerHomePage(databaseHelper).show(primaryStage, current);
            	case "Instructor " -> new InstructorHomePage(databaseHelper).show(primaryStage, current);
            	case "Staff " -> new StaffHomePage(databaseHelper).show(primaryStage, current);
            	case "Admin " -> new AdminHomePage(databaseHelper).show(primaryStage, current);
            	}
            } catch (SQLException e) {
                e.printStackTrace();
            }

        });
        
        Button messageButton = new Button("Message about Question");
        messageButton.setOnAction(a -> {
        	new NewPrivateMessagePage(databaseHelper).show(primaryStage, current, -1, questionID, -1);
        });
        
        // Button to log out of the system
		Button logoutButton = new Button("Log Out");
		logoutButton.setOnAction(a -> {
			new UserLoginPage(databaseHelper).show(primaryStage);
		});
        
		
		// HBoxes and VBox to organize and display buttons, labels and text input fields
		HBox updateTitle = new HBox(3, newQuestionTitle, submitTitle);
		updateTitle.setStyle("-fx-padding: 2; -fx-alignment: center;");
		
		HBox answerGrid = new HBox(3, enterAnswer, submitAnswer);
		answerGrid.setStyle("-fx-padding: 2; -fx-alignment: center;");
		
		HBox updateQuestionText = new HBox(3, askQuestion, submitQuestion);
		updateQuestionText.setStyle("-fx-padding: 2; -fx-alignment: center;");
		
		HBox viewReviews = new HBox(3, answerTarget, openReviews);
		viewReviews.setStyle("-fx-padding: 2; -fx-alignment: center;");
		
		HBox endPage = new HBox(3, resolvedBy, resolvedButton, backButton, logoutButton);
		endPage.setStyle("-fx-padding: 2; -fx-alignment: center;");
		
        VBox layout = new VBox(5, answerHeader, answer, answerGrid, updateTitle, updateQuestionText, 
        		viewReviews, errorLabel, messageButton, endPage);
        layout.setStyle("-fx-padding: 5; -fx-alignment: center;");
        //layout.getChildren().add(tableView);
        
        VBox header = new VBox(5, questionHeader, questionAsker, question);
        header.setStyle("-fx-padding: 5; -fx-alignment: center;");
        
        BorderPane root = new BorderPane();

        root.setTop(header);
        root.setCenter(layout);
        root.setBottom(tableView);
        
        primaryStage.setScene(new Scene(root, 800, 400));
        primaryStage.setTitle("Question Viewer Page");
        primaryStage.show();
    }
    
    public boolean validSelectFormat(String myString) {
		if(myString == null || myString.isBlank()) {
			return false;
		}
		for(char c: myString.toCharArray()) {
			if(!Character.isDigit(c)) {
				return false;
			}
		}
		return true;
	}
}
