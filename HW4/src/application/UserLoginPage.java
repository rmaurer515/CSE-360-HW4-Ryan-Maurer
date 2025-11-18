package application;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.SQLException;
import databasePart1.*;

/**
 * The UserLoginPage class provides a login interface for users to access their accounts.
 * <p>
 * It validates the user's credentials and navigates to the appropriate role-based page upon successful login.
 * If the user has multiple roles, they are redirected to a role selection page. If the user is using a one-time password,
 * they are prompted to change it before proceeding.
 */
public class UserLoginPage {

    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /**
     * Constructs the UserLoginPage with access to the database.
     *
     * @param databaseHelper the helper used to validate credentials and retrieve user roles
     */
    public UserLoginPage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the login interface on the given stage.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>Text fields for username and password</li>
     *   <li>A login button to validate credentials</li>
     *   <li>A back button to return to the setup/login selection page</li>
     *   <li>Error feedback for invalid login attempts</li>
     * </ul>
     * Upon successful login, the user is redirected to the appropriate role-based page.
     *
     * @param primaryStage the main window where the login page will be shown
     */
    public void show(Stage primaryStage) {
        TextField userNameField = new TextField();
        userNameField.setPromptText("Enter userName");
        userNameField.setMaxWidth(250);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter Password");
        passwordField.setMaxWidth(250);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");

        Button loginButton = new Button("Login");
        Button backButton = new Button("Go Back");
        backButton.setOnAction(a -> new SetupLoginSelectionPage(databaseHelper).show(primaryStage));

        loginButton.setOnAction(a -> {
            String userName = userNameField.getText();
            String password = passwordField.getText();
            try {
                User user = new User("", "", userName, "", password, "");
                RoleSelectPage roleSelectPage = new RoleSelectPage(databaseHelper);
                String role = databaseHelper.getUserRole(userName);

                if (role != null) {
                    user.setRole(role);
                    if (databaseHelper.login(user)) {
                        Session current = new Session(userName, role);

                        if (databaseHelper.getIsOneTimePass(userName)) {
                            new ChangePasswordPage(databaseHelper).show(primaryStage);
                        } else if (role.length() > 11) {
                            roleSelectPage.show(primaryStage, user, current);
                        } else {
                            switch (role) {
                                case "Student " -> new StudentHomePage(databaseHelper).show(primaryStage, current);
                                case "Reviewer " -> new ReviewerHomePage(databaseHelper).show(primaryStage, current);
                                case "Instructor " -> new InstructorHomePage(databaseHelper).show(primaryStage, current);
                                case "Staff " -> new StaffHomePage(databaseHelper).show(primaryStage, current);
                                case "Admin " -> new AdminHomePage(databaseHelper).show(primaryStage, current);
                            }
                        }
                    } else {
                        errorLabel.setText("Error logging in");
                    }
                } else {
                    errorLabel.setText("user account doesn't exist");
                }
            } catch (SQLException e) {
                System.err.println("Database error: " + e.getMessage());
                e.printStackTrace();
            }
        });

        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
        layout.getChildren().addAll(userNameField, passwordField, loginButton, backButton, errorLabel);

        primaryStage.setScene(new Scene(layout, 800, 400));
        primaryStage.setTitle("User Login");
        primaryStage.show();
    }
}
