package application;

import databasePart1.*;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Represents the initial screen shown to the first user of the system.
 * <p>
 * This page welcomes the user and prompts them to begin administrator setup.
 * It provides a button that navigates to the admin setup interface.
 */
public class FirstPage {

    /** Reference to the DatabaseHelper for database interactions. */
    private final DatabaseHelper databaseHelper;

    /**
     * Creates the FirstPage with access to the database.
     *
     * @param databaseHelper the helper used to support setup operations
     */
    public FirstPage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the first-time setup interface on the given stage.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>A welcome message for the first user</li>
     *   <li>A "Continue" button to begin administrator setup</li>
     * </ul>
     *
     * @param primaryStage the main window where the page will be shown
     */
    public void show(Stage primaryStage) {
        VBox layout = new VBox(5);

        // Label to display the welcome message for the first user
        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");
        Label userLabel = new Label("Hello..You are the first person here. \nPlease select continue to setup administrator access");
        userLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Button continueButton = new Button("Continue");
        // Button to navigate to the SetupAdmin page
        continueButton.setOnAction(a -> {
            new AdminSetupPage(databaseHelper).show(primaryStage);
        });

        layout.getChildren().addAll(userLabel, continueButton);
        Scene firstPageScene = new Scene(layout, 800, 400);

        // Set the scene to primary stage
        primaryStage.setScene(firstPageScene);
        primaryStage.setTitle("First Page");
        primaryStage.show();
    }
}
