package application;

import java.sql.SQLException;

import databasePart1.DatabaseHelper;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Provides an interface for administrators to change a user's role.
 * <p>
 * The page displays checkboxes for each available role (Student, Reviewer, Instructor, Staff, Admin).
 * The selected roles are saved to the database and the admin is returned to the home page.
 */
public class ChangeRolePage {

    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /**
     * Creates the ChangeRolePage with access to the database.
     *
     * @param databaseHelper the helper used to update user roles
     */
    public ChangeRolePage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the role selection interface for a specific user.
     * <p>
     * The admin can select one or more roles using checkboxes. When confirmed,
     * the selected roles are saved to the database, and the admin is redirected
     * to the home page.
     *
     * @param primaryStage the main window where the page will be shown
     * @param userName the username of the account being modified
     * @param current the current session representing the logged-in admin
     */
    public void show(Stage primaryStage, String userName, Session current) {

        CheckBox studentRole = new CheckBox();
        studentRole.setText("Student");

        CheckBox reviewerRole = new CheckBox();
        reviewerRole.setText("Reviewer");

        CheckBox instructorRole = new CheckBox();
        instructorRole.setText("Instructor");

        CheckBox staffRole = new CheckBox();
        staffRole.setText("Staff");

        CheckBox adminRole = new CheckBox();
        adminRole.setText("Admin");

        Button okButton = new Button("OK");
        okButton.setOnAction(a -> {
            String roles = "";
            if (studentRole.isSelected()) { roles += "Student "; }
            if (reviewerRole.isSelected()) { roles += "Reviewer "; }
            if (instructorRole.isSelected()) { roles += "Instructor "; }
            if (staffRole.isSelected()) { roles += "Staff "; }
            if (adminRole.isSelected()) { roles += "Admin "; }
            databaseHelper.setRole(userName, roles);
            try {
                new AdminHomePage(databaseHelper).show(primaryStage, current);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });

        VBox layout = new VBox(10, studentRole, reviewerRole, instructorRole, staffRole, adminRole, okButton);
        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

        Scene userScene = new Scene(layout, 800, 400);

        // Set the scene to primary stage
        primaryStage.setScene(userScene);
        primaryStage.setTitle("Change Role Page");
    }
}
