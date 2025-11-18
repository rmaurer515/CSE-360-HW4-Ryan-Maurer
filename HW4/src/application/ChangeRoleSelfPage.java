package application;

import java.sql.SQLException;

import databasePart1.DatabaseHelper;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Provides an interface for an admin user to modify their own roles.
 * <p>
 * This page allows the admin to select additional roles (Student, Reviewer, Instructor, Staff)
 * while always retaining the Admin role. The selected roles are saved to the database,
 * and the user is redirected to the admin home page.
 */
public class ChangeRoleSelfPage {

    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /**
     * Creates the ChangeRoleSelfPage with access to the database.
     *
     * @param databaseHelper the helper used to update user roles
     */
    public ChangeRoleSelfPage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the role selection interface for the current admin user.
     * <p>
     * The user can select one or more roles using checkboxes. The Admin role is always included.
     * After saving the selected roles, the user is redirected to the admin home page.
     *
     * @param primaryStage the main window where the page will be shown
     * @param userName the username of the admin modifying their own roles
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

        Button okButton = new Button("OK");
        okButton.setOnAction(a -> {
            String roles = "";
            if (studentRole.isSelected()) { roles += "Student "; }
            if (reviewerRole.isSelected()) { roles += "Reviewer "; }
            if (instructorRole.isSelected()) { roles += "Instructor "; }
            if (staffRole.isSelected()) { roles += "Staff "; }
            roles += "Admin "; // Always include Admin role

            databaseHelper.setRole(userName, roles);
            try {
                new AdminHomePage(databaseHelper).show(primaryStage, current);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });

        VBox layout = new VBox(10, studentRole, reviewerRole, instructorRole, staffRole, okButton);
        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

        Scene userScene = new Scene(layout, 800, 400);

        // Set the scene to primary stage
        primaryStage.setScene(userScene);
        primaryStage.setTitle("Change Role Self Page");
    }
}
