package application;

import databasePart1.DatabaseHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * The StudentHomePage class provides the main interface for users with the Student role.
 * <p>
 * Students can view and interact with questions, update reviewer preferences, request reviewer status,
 * and access private messages. The page includes a searchable table of questions and input fields
 * for navigation and feedback.
 */
public class StudentHomePage {

    /**
     * A lightweight data structure used to represent related rows (e.g., questions or answers)
     * for display or sorting purposes.
     * <p>
     * This class is referenced by DatabaseHelper and must remain public and static.
     */
    public static class RelatedRow {
        /** Unique identifier of the item (question or answer). */
        public final int id;

        /** Title of the item. */
        public final String title;

        /** Preview snippet of the item content. */
        public final String preview;

        /** Author of the item. */
        public final String author;

        /** Creation timestamp in epoch milliseconds. */
        public final long createdAtEpoch;

        /**
         * Constructs a RelatedRow with the given metadata.
         *
         * @param id the unique ID of the item
         * @param title the title of the item
         * @param preview a short preview of the content
         * @param author the author of the item
         * @param createdAtEpoch the creation time in epoch milliseconds
         */
        public RelatedRow(int id, String title, String preview, String author, long createdAtEpoch) {
            this.id = id;
            this.title = title;
            this.preview = preview;
            this.author = author;
            this.createdAtEpoch = createdAtEpoch;
        }
    }

    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /**
     * Constructs the StudentHomePage with access to the database.
     *
     * @param databaseHelper the helper used to retrieve and manage student-related data
     */
    public StudentHomePage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the student interface on the given stage.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>A table of questions</li>
     *   <li>Text fields for entering a question ID or reviewer username</li>
     *   <li>Buttons for opening questions, updating reviewer preferences, and logging out</li>
     *   <li>Error feedback for invalid input</li>
     * </ul>
     *
     * @param primaryStage the main window where the page will be shown
     * @param current the current session representing the logged-in student
     */
    public void show(Stage primaryStage, Session current) {

        QuestionsTableView tableView = new QuestionsTableView();
        Questions questionList = new Questions();

        // Header for the page
        Label userLabel = new Label("Hello, Student!");
        userLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Label for question ID input
        Label questionLabel = new Label("Type here to update Question");
        userLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Label for reviewer username input
        Label reviewerOptions = new Label("Type here to update Reviewer options");
        userLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Button to logout of the system
        Button logoutButton = new Button("Log Out");
        logoutButton.setOnAction(a -> {
            new UserLoginPage(databaseHelper).show(primaryStage);
        });

        // Text field used to enter question ID
        TextField enterQuestion = new TextField();
        enterQuestion.setPromptText("Enter Question ID");
        enterQuestion.setMaxWidth(250);

        // Text field used to enter reviewer username
        TextField enterReviewer = new TextField();
        enterReviewer.setPromptText("Enter Reviewer UserName");
        enterReviewer.setMaxWidth(250);

        // Label used to provide error feedback to user
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");

        // Button used to access a question page and view/edit answers
		Button enterButton = new Button("Open Question");
		enterButton.setOnAction(a -> {
			String questionID = enterQuestion.getText().trim();
			String err = InputTextEvaluator.evaluateInput(questionID);
				if(err == "") {
					if(questionID.matches("\\d+")) {								// Checks to see if entered Question ID is a numerical number
						int matchesID = Integer.parseInt(questionID);
						if(databaseHelper.doesQuestionExist(matchesID)) {
							try {
								boolean isResolved = databaseHelper.ifResolved(matchesID);
								new ViewQuestionPage(databaseHelper, current, matchesID, isResolved).show(primaryStage);
								}catch (SQLException e) {
									e.printStackTrace();
								}
		    		 		}
		    		 		else {
		    		 			errorLabel.setText("Please enter valid Question ID");
		    		 		}
						
					}else {
						errorLabel.setText("Please enter only a number for Question ID");  
					}
				}else {
					errorLabel.setText(err);
				}
	     });
		
		Button reviewerButton = new Button("Update Reviewer");
		reviewerButton.setOnAction(a -> {
			String reviewerUsername = enterReviewer.getText().trim();
			String err = InputTextEvaluator.evaluateInput(reviewerUsername);
				if(err == "") {
					if(databaseHelper.doesUserExist(reviewerUsername) && !reviewerUsername.equals(current.getSessionUserName())) {								// Checks to see if entered Question ID is a numerical number

						if(databaseHelper.getUserRole(reviewerUsername).contains("Reviewer")) {
								new ReviewerUpdatePage(databaseHelper).show(primaryStage, reviewerUsername, current);
						}else {
		    		 			errorLabel.setText("That User is not a current Reviewer");
		    		 	}
					}else {
						errorLabel.setText("Please enter a valid UserName other than your own");  
					}
				}else {
					errorLabel.setText(err);
				}
	    });


		// Button used to access the page to ask a question.
		Button questionButton = new Button("Question");
		questionButton.setOnAction(a -> {
			
			new AskAQuestionPage(databaseHelper, current).show(primaryStage);
		});
		
		ObservableList<Question> allQuestions = FXCollections.observableArrayList();
		try {
			questionList = databaseHelper.loadAllQuestions(current.getSessionUserName());
			allQuestions.setAll(questionList.allNewestFirst());
		} catch (SQLException e) {
			e.printStackTrace();
		}
		tableView.setItems(allQuestions);

	    try {
	    	questionList = databaseHelper.loadAllQuestions(current.getSessionUserName());
	    	for (Question q : questionList.allNewestFirst()) {
	    		q.updateUnreadMessageBadge(databaseHelper, current.getSessionUserName());
	    	}
	    	allQuestions.setAll(questionList.allNewestFirst());
	    } catch (SQLException e) {
	    	e.printStackTrace();
	    }
	    
	    Button messageButton = new Button("Private Messages");
	    messageButton.setOnAction(a -> {
	    	new PrivateMessagePage(databaseHelper).show(primaryStage, current);
	    });
	    
	    // Request to be reviewer button
	    Button requestReviewerButton = new Button("Request to be Reviewer");
	    requestReviewerButton.setOnAction(a -> {
	        databaseHelper.setReviewerRequestStatus(current.getSessionUserName(), "REQUESTED");
	        errorLabel.setText("Reviewer request submitted.");
	    });
		
	    // Set the scene to primary stage
		// HBox holds search utilities
		HBox search = new HBox(3, questionLabel, enterQuestion, enterButton);
		search.setStyle("-fx-alignment: center;");
		
		HBox reviewerLine = new HBox(3,reviewerOptions, enterReviewer, reviewerButton);
		reviewerLine.setStyle("-fx-alignment: center;");
		
		// VBox organizes the HBox and label
		VBox layout = new VBox(10, userLabel, questionButton, search, reviewerLine, requestReviewerButton, errorLabel, messageButton, logoutButton);
        layout.setStyle("-fx-padding: 10; -fx-alignment: center;");
		layout.getChildren().add(tableView);
	    Scene userScene = new Scene(layout, 800, 400);
	    
	    primaryStage.setScene(userScene);
	    primaryStage.setTitle("Student Page");

    	
    }
}
