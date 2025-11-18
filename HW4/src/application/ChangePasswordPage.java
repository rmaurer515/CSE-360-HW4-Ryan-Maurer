package application;

import databasePart1.DatabaseHelper;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * Provides a user interface for changing a user's password.
 * <p>
 * This page allows users to enter their username and a new password.
 * If the credentials are valid, the password is updated in the database,
 * and the user is redirected to the login page. It also handles login validation
 * and redirects based on user roles.
 */
public class ChangePasswordPage {

    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /**
     * Creates the ChangePasswordPage with access to the database.
     *
     * @param databaseHelper the helper used to validate and update user credentials
     */
    public ChangePasswordPage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the password change interface on the given stage.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>Username and password input fields</li>
     *   <li>Validation of user existence and password strength</li>
     *   <li>Database update for password and one-time pass status</li>
     *   <li>Role-based redirection after login</li>
     *   <li>Error messages for invalid input or login failure</li>
     * </ul>
     *
     * @param primaryStage the main window where the page will be shown
     */
    public void show(Stage primaryStage) {
        // Input field for the user's userName, password
        TextField userNameField = new TextField();
        userNameField.setPromptText("Enter userName");
        userNameField.setMaxWidth(250);

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter Password");
        passwordField.setMaxWidth(250);

        // Label to display error messages
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");

        Button loginButton = new Button("Login");

        loginButton.setOnAction(a -> {
            // Retrieve user inputs
            String userName = userNameField.getText();
            String password = passwordField.getText();
            try {
                User user = new User("", "", userName, "", password, "");
                RoleSelectPage RoleSelectPage = new RoleSelectPage(databaseHelper);

                if ((databaseHelper.doesUserExist(userName)) && (PasswordEvaluator.evaluatePassword(password).equals(""))) {
                    databaseHelper.setUserPassword(userName, password);
                    databaseHelper.setIsOneTimePass(userName, false);
                    new UserLoginPage(databaseHelper).show(primaryStage);

                    // Retrieve the user's role from the database using userName
                    String role = databaseHelper.getUserRole(userName);

                    if (role != null) {
                        user.setRole(role);
                        if (databaseHelper.login(user)) {
                            Session current = new Session(userName, role);
                            // Role string length must be greater than 10 if multiple roles

                            if (role.length() > 11) {
                                new UserLoginPage(databaseHelper).show(primaryStage);
                            }
                            // Goes to applicable role
                            else {
                                switch (role) {
                                    case "Student " -> new UserLoginPage(databaseHelper).show(primaryStage);
                                    case "Reviewer " -> new UserLoginPage(databaseHelper).show(primaryStage);
                                    case "Instructor " -> new UserLoginPage(databaseHelper).show(primaryStage);
                                    case "Staff " -> new UserLoginPage(databaseHelper).show(primaryStage);
                                    case "Admin " -> new UserLoginPage(databaseHelper).show(primaryStage);
                                }
                            }
                        } else {
                            // Display an error if the login fails
                            errorLabel.setText("Error logging in");
                        }
                    } else {
                        // Display an error if the account does not exist
                        errorLabel.setText("user account doesn't exists");
                    }
                }
            } catch (SQLException e) {
                System.err.println("Database error: " + e.getMessage());
                e.printStackTrace();
            }
        });

        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
        layout.getChildren().addAll(userNameField, passwordField, loginButton, errorLabel);

        primaryStage.setScene(new Scene(layout, 800, 400));
        primaryStage.setTitle("Change Password Page");
        primaryStage.show();
    }
}
