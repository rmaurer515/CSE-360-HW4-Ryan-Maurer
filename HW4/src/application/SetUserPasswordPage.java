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
 * The SetUserPasswordPage class allows an admin to assign a temporary password to a user.
 * <p>
 * This page is typically used during account setup or password resets. It sets the user's password
 * and marks it as a one-time password, requiring the user to change it upon first login.
 */
public class SetUserPasswordPage {

    /** Helper for database operations. */
	private final DatabaseHelper databaseHelper;

    /**
     * Constructs the SetUserPasswordPage with access to the database.
     *
     * @param databaseHelper the helper used to update user credentials
     */
    public SetUserPasswordPage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the password assignment interface for the specified user.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>A text field to enter the temporary password</li>
     *   <li>A confirmation label showing the target username</li>
     *   <li>An OK button to save the password and mark it as one-time use</li>
     *   <li>Redirects to the AdminHomePage after completion</li>
     * </ul>
     *
     * @param primaryStage the main window where the page will be shown
     * @param username the username of the account being updated
     * @param current the current session representing the logged-in admin
     */
    public void show(Stage primaryStage, String username, Session current) {
    	TextField tempPassField = new TextField();
    	tempPassField.setPromptText("Temporary Password");
    	tempPassField.setMaxWidth(250);

    	String announcement = String.format("Type temporary password for %s", username);
    	Label confirmLabel = new Label(announcement);
    	confirmLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

    	Button okButton = new Button("OK");
    	okButton.setOnAction(a -> {
    		String password = tempPassField.getText();
    		databaseHelper.setUserPassword(username, password);
    		databaseHelper.setIsOneTimePass(username, true);
    		try {
				new AdminHomePage(databaseHelper).show(primaryStage, current);
			} catch (SQLException e) {
				e.printStackTrace();
			}
    	});

	    Label userLabel = new Label("Are you sure?");
	    userLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

	    VBox layout = new VBox(10, userLabel, tempPassField, confirmLabel, okButton);
	    layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

	    Scene userScene = new Scene(layout, 800, 400);

	    // Set the scene to primary stage
	    primaryStage.setScene(userScene);
	    primaryStage.setTitle("Delete User Page");
    }
}
