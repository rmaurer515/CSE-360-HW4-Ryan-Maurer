package application;

import databasePart1.*;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Displays a page where an admin can generate and view an invitation code.
 * <p>
 * This page includes a button that triggers code generation via the database,
 * and a label that displays the resulting code. It is used to onboard new users
 * with a system-generated invitation.
 */
public class InvitationPage {

    /**
     * Shows the invitation code generation interface on the given stage.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>A title label</li>
     *   <li>A button to generate the invitation code</li>
     *   <li>A label to display the generated code</li>
     * </ul>
     *
     * @param databaseHelper an instance of DatabaseHelper to handle database operations
     * @param primaryStage the main window where the page will be shown
     */
    public void show(DatabaseHelper databaseHelper, Stage primaryStage) {
        VBox layout = new VBox();
        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

        // Label to display the title of the page
        Label userLabel = new Label("Invite ");
        userLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Button to generate the invitation code
        Button showCodeButton = new Button("Generate Invitation Code");

        // Label to display the generated invitation code
        Label inviteCodeLabel = new Label("");
        inviteCodeLabel.setStyle("-fx-font-size: 14px; -fx-font-style: italic;");

        showCodeButton.setOnAction(a -> {
            // Generate the invitation code using the databaseHelper and set it to the label
            String invitationCode = databaseHelper.generateInvitationCode();
            inviteCodeLabel.setText(invitationCode);
        });

        layout.getChildren().addAll(userLabel, showCodeButton, inviteCodeLabel);
        Scene inviteScene = new Scene(layout, 800, 400);

        // Set the scene to primary stage
        primaryStage.setScene(inviteScene);
        primaryStage.setTitle("Invite Page");
    }
}
