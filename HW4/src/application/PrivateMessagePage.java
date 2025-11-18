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
 * This page allows the user to create new private messages (unlinked to a question),
 * view private messages sent to them, and reply to private messages.
 * <p>
 * Users can:
 * <ul>
 *   <li>View a table of received messages</li>
 *   <li>Open a message by entering its ID</li>
 *   <li>Compose a new private message</li>
 *   <li>Return to the student home page</li>
 * </ul>
 */
public class PrivateMessagePage {

    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /**
     * Constructs the PrivateMessagePage with access to the database.
     *
     * @param databaseHelper the helper used to retrieve and store messages
     */
    public PrivateMessagePage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the private messaging interface on the given stage.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>A greeting and logout button</li>
     *   <li>A table of messages received by the current user</li>
     *   <li>A text field and button to open a message by ID</li>
     *   <li>A button to compose a new message</li>
     * </ul>
     * If the entered ID is invalid or not found, an error message is displayed.
     *
     * @param primaryStage the main window where the page will be shown
     * @param current the current session representing the logged-in user
     */
    public void show(Stage primaryStage, Session current) {

        QuestionsTableView tableView = new QuestionsTableView();
        String greeting = String.format("Hello, %s!", current.getSessionUserName());

        // Header for the page
        Label userLabel = new Label(greeting);
        userLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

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

        TextField idField = new TextField();
        idField.setPromptText("Message ID");
        idField.setMaxWidth(250);

        // Label used to provide error feedback to user
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");

        // TODO: Catch invalid IDs
        Button openButton = new Button("Open");
        openButton.setOnAction(a -> {
            String targetIDInput = idField.getText().trim();
            if (validSelectFormat(targetIDInput)) {
                int targetID = Integer.parseInt(targetIDInput);
                if (databaseHelper.validMessageID(targetID)) {
                    new ViewMessagePage(databaseHelper).show(primaryStage, current, targetID);
                } else {
                    errorLabel.setText("Inputed ID not found.");
                    System.err.print("Invalid integer for message ID");
                }
            } else {
                errorLabel.setText("Inputed ID not found.");
                System.err.print("Invalid integer for message ID");
            }
        });

        HBox searchBox = new HBox(0, idField, openButton);
        searchBox.setStyle("-fx-padding: 20; -fx-alignment: center;");

        MyMessageTableView messagesTableView = new MyMessageTableView();
        ObservableList<Message> messageList = null;
        try {
            messageList = databaseHelper.getAllMessages(current.getSessionUserName());
        } catch (SQLException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        messagesTableView.setItems(messageList);

        Button messageButton = new Button("New Message");
        messageButton.setOnAction(a -> {
            new NewPrivateMessagePage(databaseHelper).show(primaryStage, current, -1, -1, -1);
        });

        // Set the scene to primary stage
        // VBox organizes the HBox and label
        VBox layout = new VBox(10, userLabel, searchBox, errorLabel, messageButton, backButton);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
        layout.getChildren().add(messagesTableView);
        Scene userScene = new Scene(layout, 800, 400);

        primaryStage.setScene(userScene);
        primaryStage.setTitle("Private Messages");
    }

    /**
     * Validates whether the given string is a non-empty numeric string.
     *
     * @param myString the string to validate
     * @return true if the string is a valid numeric ID, false otherwise
     */
    public boolean validSelectFormat(String myString) {
        if (myString == null || myString.isBlank()) {
            return false;
        }
        for (char c : myString.toCharArray()) {
            if (!Character.isDigit(c)) {
                return false;
            }
        }
        return true;
    }
}


