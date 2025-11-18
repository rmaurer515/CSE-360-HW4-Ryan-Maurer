package application;

import java.sql.SQLException;

import databasePart1.DatabaseHelper;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Provides an interface for administrators to delete a user account.
 * <p>
 * The page prompts the admin to type "Yes" to confirm deletion. If confirmed,
 * and the admin is not attempting to delete their own account, the user is removed
 * from the database and the admin is redirected to the home page.
 */
public class DeleteUserPage {

    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /**
     * Creates the DeleteUserPage with access to the database.
     *
     * @param databaseHelper the helper used to delete user accounts
     */
    public DeleteUserPage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the user deletion confirmation interface.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>A confirmation prompt asking the admin to type "Yes"</li>
     *   <li>A check to prevent self-deletion</li>
     *   <li>Database removal of the specified user</li>
     *   <li>Redirection to the admin home page upon success</li>
     * </ul>
     *
     * @param primaryStage the main window where the page will be shown
     * @param username the username of the account to be deleted
     * @param current the current session representing the logged-in admin
     */
    public void show(Stage primaryStage, String username, Session current) {
        TextField yesField = new TextField();
        yesField.setPromptText("Yes");
        yesField.setMaxWidth(250);

        Label confirmLabel = new Label("Type Yes to confirm");
        confirmLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button okButton = new Button("OK");
        okButton.setOnAction(a -> {
            if ((yesField.getText().equals("Yes")) && (!current.getSessionUserName().equals(username))) {
                databaseHelper.deleteUser(username);
                try {
                    new AdminHomePage(databaseHelper).show(primaryStage, current);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        });

        Label userLabel = new Label("Are you sure?");
        userLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        VBox layout = new VBox(10, userLabel, yesField, confirmLabel, okButton);
        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

        Scene userScene = new Scene(layout, 800, 400);

        // Set the scene to primary stage
        primaryStage.setScene(userScene);
        primaryStage.setTitle("Delete User Page");
    }
}
