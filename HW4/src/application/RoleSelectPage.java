package application;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.application.Platform;

import java.sql.SQLException;

import databasePart1.*;

/**
 * The RoleSelectPage class displays a welcome screen for authenticated users.
 * <p>
 * It allows users with multiple roles to navigate to their respective pages based on their role.
 * Buttons are enabled or disabled depending on the user's assigned roles.
 * A quit button is also provided to exit the application and close the database connection.
 */
public class RoleSelectPage {

    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /**
     * Constructs the RoleSelectPage with access to the database.
     *
     * @param databaseHelper the helper used to manage database connections and role-based navigation
     */
    public RoleSelectPage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the role selection interface on the given stage.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>A welcome label</li>
     *   <li>Buttons for each role (Student, Reviewer, Instructor, Staff, Admin)</li>
     *   <li>Each button is enabled only if the user has that role</li>
     *   <li>A quit button to exit the application</li>
     * </ul>
     *
     * @param primaryStage the main window where the page will be shown
     * @param user the authenticated user whose roles determine button access
     * @param current the current session representing the logged-in user
     */
    public void show(Stage primaryStage, User user, Session current) {

        // Adds buttons for all roles (button enabled for user's roles)
        VBox layout = new VBox(5);
        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

        Label welcomeLabel = new Label("Welcome!!");
        welcomeLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Button to log into Student Role - disabled if user doesn't have Student Role
        Button studentButton = new Button("Student");
        studentButton.setDisable(!user.getRole().contains("Student"));
        studentButton.setOnAction(a -> {
        	current.setSessionRoles("Student ");
            new StudentHomePage(databaseHelper).show(primaryStage, current);
        });

        // Button to log into Reviewer Role - disabled if user doesn't have Reviewer Role
        Button reviewerButton = new Button("Reviewer");
        reviewerButton.setDisable(!user.getRole().contains("Reviewer"));
        reviewerButton.setOnAction(a -> {
        	current.setSessionRoles("Reviewer ");
            new ReviewerHomePage(databaseHelper).show(primaryStage, current);
        });

        // Button to log into Instructor Role - disabled if user doesn't have Instructor Role
        Button instructorButton = new Button("Instructor");
        instructorButton.setDisable(!user.getRole().contains("Instructor"));
        instructorButton.setOnAction(a -> {
        	current.setSessionRoles("Instructor ");
            new InstructorHomePage(databaseHelper).show(primaryStage, current);
        });

        // Button to log into Staff Role - disabled if user doesn't have Staff Role
        Button staffButton = new Button("Staff");
        staffButton.setDisable(!user.getRole().contains("Staff"));
        staffButton.setOnAction(a -> {
        	current.setSessionRoles("Staff ");
            new StaffHomePage(databaseHelper).show(primaryStage, current);
        });

        // Button to log into Admin Role - disabled if user doesn't have Admin Role
        Button adminButton = new Button("Admin");
        adminButton.setDisable(!user.getRole().contains("Admin"));
        adminButton.setOnAction(a -> {
            try {
            	current.setSessionRoles("Admin ");
                new AdminHomePage(databaseHelper).show(primaryStage, current);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });

        // Button to quit the application
        Button quitButton = new Button("Quit");
        quitButton.setOnAction(a -> {
            databaseHelper.closeConnection();
            Platform.exit(); // Exit the JavaFX application
        });

        layout.getChildren().addAll(welcomeLabel, studentButton, quitButton,
                reviewerButton, instructorButton, staffButton, adminButton);
        Scene welcomeScene = new Scene(layout, 800, 400);

        // Set the scene to primary stage
        primaryStage.setScene(welcomeScene);
        primaryStage.setTitle("Welcome Page");
    }
}
