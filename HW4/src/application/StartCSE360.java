package application;

import javafx.application.Application;
import javafx.stage.Stage;
import java.sql.SQLException;

import databasePart1.DatabaseHelper;

/**
 * The StartCSE360 class serves as the entry point for launching the application.
 * <p>
 * It initializes the database connection and determines the appropriate landing page
 * based on whether any user accounts exist. If the database is empty, it redirects to
 * the first-time setup page. Otherwise, it shows the login/setup selection screen.
 */
public class StartCSE360 extends Application {

    /** Shared database helper instance used throughout the application. */
    private static final DatabaseHelper databaseHelper = new DatabaseHelper();

    /**
     * Main method that launches the JavaFX application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * Initializes the application and displays the appropriate starting page.
     * <p>
     * Behavior:
     * <ul>
     *   <li>Connects to the database</li>
     *   <li>If no users exist, shows the FirstPage to create an Admin account</li>
     *   <li>If users exist, shows the SetupLoginSelectionPage for login or account creation</li>
     * </ul>
     *
     * @param primaryStage the main window where the application UI will be displayed
     */
    @Override
    public void start(Stage primaryStage) {
        try {
            // Connect to the database
            databaseHelper.connectToDatabase();

            // If no current users exist, create first account as Admin
            if (databaseHelper.isDatabaseEmpty()) {
                new FirstPage(databaseHelper).show(primaryStage);
            } else {
                // If other accounts exist, redirect to SetupLogin page to either create account or log in
                new SetupLoginSelectionPage(databaseHelper).show(primaryStage);
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
}
