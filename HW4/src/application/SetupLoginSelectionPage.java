package application;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import databasePart1.*;

/**
 * The SetupLoginSelectionPage class allows users to choose between setting up a new account
 * or logging into an existing account.
 * <p>
 * It provides two buttons for navigation: one to the account setup page and one to the login page.
 * This is typically the first screen shown to unauthenticated users.
 */
public class SetupLoginSelectionPage {

    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /**
     * Constructs the SetupLoginSelectionPage with access to the database.
     *
     * @param databaseHelper the helper used to support setup and login workflows
     */
    public SetupLoginSelectionPage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the setup/login selection interface on the given stage.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>A "SetUp" button that navigates to the account creation page</li>
     *   <li>A "Login" button that navigates to the login page</li>
     * </ul>
     * Both buttons are centered in a vertical layout.
     *
     * @param primaryStage the main window where the page will be shown
     */
    public void show(Stage primaryStage) {

        // Buttons to select Login / Setup options that redirect to respective pages
        Button setupButton = new Button("SetUp");
        Button loginButton = new Button("Login");

        // Button to navigate to Setup page
        setupButton.setOnAction(a -> {
            new SetupAccountPage(databaseHelper).show(primaryStage);
        });

        // Button to navigate to Login page
        loginButton.setOnAction(a -> {
            new UserLoginPage(databaseHelper).show(primaryStage);
        });

        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
        layout.getChildren().addAll(setupButton, loginButton);

        primaryStage.setScene(new Scene(layout, 800, 400));
        primaryStage.setTitle("Account Setup");
        primaryStage.show();
    }
}
