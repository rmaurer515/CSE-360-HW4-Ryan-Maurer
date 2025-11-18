package application;

import databasePart1.DatabaseHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.sql.SQLException;

/**
 * This page allows the user to create new private messages.
 * <p>
 * Users can enter a recipient username and message body, then send the message.
 * If the recipient exists, the message is stored in the database and the user is redirected
 * to the PrivateMessagePage. Otherwise, an error message is displayed.
 */
public class NewPrivateMessagePage {

    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /**
     * Constructs the NewPrivateMessagePage with access to the database.
     *
     * @param databaseHelper the helper used to store messages and validate users
     */
    public NewPrivateMessagePage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the interface for composing and sending a private message.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>A text field for the recipient's username</li>
     *   <li>A text area for the message body</li>
     *   <li>A send button to submit the message</li>
     *   <li>A back button to return to the PrivateMessagePage</li>
     *   <li>Error feedback if the recipient is invalid</li>
     * </ul>
     *
     * @param primaryStage the main window where the page will be shown
     * @param current the current session representing the logged-in user
     * @param replyID the ID of the message being replied to (if applicable)
     * @param questionID the ID of the related question (if applicable)
     */
    public void show(Stage primaryStage, Session current, int replyID, int questionID, int reviewID) {

        String errorMessage = "";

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

        // TODO: Label used to provide error feedback to user
        Label errorLabel = new Label(errorMessage);
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");

        TextArea messageBodyArea = new TextArea();
        messageBodyArea.setWrapText(true);
        messageBodyArea.setPromptText("Enter your message here");
        messageBodyArea.setMaxWidth(500);

        TextField userToField = new TextField();
        userToField.setPromptText("User recieving");

        Button sendButton = new Button("Send");
        sendButton.setOnAction(a -> {
            String messageBody = messageBodyArea.getText();
            String userTo = userToField.getText();
            if (databaseHelper.doesUserExist(userTo)) {
                try {
                    databaseHelper.addMessage(current.getSessionUserName(), userTo, messageBody, replyID, questionID, reviewID, false);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
                new PrivateMessagePage(databaseHelper).show(primaryStage, current);
            } else {
                errorLabel.setText("Could not find user, try again.");
                System.err.print("User entered invalid userName");
            }
        });

        // Set the scene to primary stage
        // VBox organizes the HBox and label
        VBox layout = new VBox(10, userToField, messageBodyArea, sendButton, backButton);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
        Scene userScene = new Scene(layout, 800, 400);

        primaryStage.setScene(userScene);
        primaryStage.setTitle("New Private Message");
    }
}
