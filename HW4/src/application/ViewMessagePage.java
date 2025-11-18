package application;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import databasePart1.*;

/**
 * The ViewMessagePage class displays the contents of a private message to the user.
 * <p>
 * It shows the sender's name, the message body, and provides a reply button.
 * When opened, the message is marked as seen in the database.
 */
public class ViewMessagePage {

    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /**
     * Constructs the ViewMessagePage with access to the database.
     *
     * @param databaseHelper the helper used to retrieve and update message data
     */
    public ViewMessagePage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the message view interface for a specific message.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>The sender's username</li>
     *   <li>The message body</li>
     *   <li>A reply button that opens the NewPrivateMessagePage</li>
     * </ul>
     * The message is marked as seen when this page is opened.
     *
     * @param primaryStage the main window where the page will be shown
     * @param current the current session representing the logged-in user
     * @param messageID the ID of the message to be displayed
     */
    public void show(Stage primaryStage, Session current, int messageID) {
        String userFrom = databaseHelper.getUserFrom(messageID);
        String messageBody = databaseHelper.getMessageBody(messageID);
        int questionID = databaseHelper.getMessageQuestionID(messageID);
        int reviewID = databaseHelper.getMessageReviewID(messageID);
        databaseHelper.markSeen(messageID);

        Label userFromLabel = new Label(userFrom);
        userFromLabel.setStyle("-fx-font-size: 20px; -fx-font-style: italic;");

        Label messageLabel = new Label(messageBody);
        messageLabel.setStyle("-fx-font-size: 14px; -fx-font-style: italic;");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(500);

        Button replyButton = new Button("Reply");
        replyButton.setOnAction(a -> {
            new NewPrivateMessagePage(databaseHelper).show(primaryStage, current, messageID, questionID, reviewID);
        });

        VBox layout = new VBox(10, userFromLabel, messageLabel, replyButton);
        layout.setStyle("-fx-padding: 5; -fx-alignment: center;");

        primaryStage.setScene(new Scene(layout, 800, 400));
        primaryStage.setTitle("View Message Page");
        primaryStage.show();
    }
}
