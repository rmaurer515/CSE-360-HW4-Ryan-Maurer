package application;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

import databasePart1.*;

public class ViewReviewsPage {
	private final DatabaseHelper databaseHelper;
    
    public ViewReviewsPage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }
    
    @SuppressWarnings("unchecked")
	public void show(Stage primaryStage, Session current, int answerID, int questionID) throws SQLException {
    	String answerBody = databaseHelper.getAnswerText(answerID);
    	String userFrom = databaseHelper.getAnswerAuthor(answerID);
    	
    	
    	Label userFromLabel = new Label(userFrom);
    	userFromLabel.setStyle("-fx-font-size: 20px; -fx-font-style: italic;");
    	
    	Label messageLabel = new Label(answerBody);
    	messageLabel.setStyle("-fx-font-size: 14px; -fx-font-style: italic;");
    	messageLabel.setWrapText(true);
    	messageLabel.setMaxWidth(500);
    	
    	TextField targetReviewID = new TextField();
    	targetReviewID.setPromptText("User recieving");  
    	
    	Button messageButton = new Button("Message about");
    	messageButton.setOnAction(a -> {
    		int reviewID = Integer.parseInt(targetReviewID.getText());
    		new NewPrivateMessagePage(databaseHelper).show(primaryStage, current, -1, questionID, reviewID);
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
            //new StudentHomePage(databaseHelper).show(primaryStage, current);
        });
    	
    	MyReviewTableView reviewsTableView = new MyReviewTableView();
		ObservableList<Review> messageList;
		messageList = databaseHelper.getAllTrustedReviews(answerID, current.getSessionUserName(), 5);
		for(int i = 4; i > 0; i--) {
			try {
				messageList = FXCollections.concat(messageList,
						databaseHelper.getAllTrustedReviews(answerID, current.getSessionUserName(), i));
				
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		for(int i = 5; i > 0; i--) {
			try {
				messageList = FXCollections.concat(messageList,
						databaseHelper.getUntrustedReviews(answerID, current.getSessionUserName(), i));
				
			} catch (SQLException e) {
				e.printStackTrace();
			}
		}
		reviewsTableView.setItems(messageList);
    	
    	HBox messageReviewer = new HBox(3, targetReviewID, messageButton, backButton);
    	
    	 VBox layout = new VBox(10, userFromLabel, messageLabel, messageReviewer, reviewsTableView);
         layout.setStyle("-fx-padding: 5; -fx-alignment: center;");
         
         primaryStage.setScene(new Scene(layout, 800, 400));
         primaryStage.setTitle("View Message Page");
         primaryStage.show();    	
    }
    
}
