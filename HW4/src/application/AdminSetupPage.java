package application;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

import databasePart1.*;

/**
 * Handles the setup process for creating an administrator account.
 * <p>
 * This page is intended for the first user to initialize the system by entering
 * admin credentials. It collects user input, validates the username and password,
 * and registers the admin account in the database.
 */
public class AdminSetupPage {

    /** Provides access to database operations. */
    private final DatabaseHelper databaseHelper;

    /**
     * Creates the admin setup page with access to the database.
     *
     * @param databaseHelper the helper used to register the admin account
     */
    public AdminSetupPage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the administrator setup interface on the given stage.
     * <p>
     * The interface includes input fields for first name, last name, username,
     * email, and password. It validates the entered data, checks for username and
     * password issues, and registers the admin account if valid. If registration
     * succeeds, the user is redirected to the login page.
     *
     * @param primaryStage the main window where the setup page will be shown
     */
    public void show(Stage primaryStage) {
        // Input fields for user's First Name
        TextField firstNameField = new TextField();
        firstNameField.setPromptText("Enter First Name");
        firstNameField.setMaxWidth(250);

        // Input fields for user's Last Name
        TextField lastNameField = new TextField();
        lastNameField.setPromptText("Enter Last Name");
        lastNameField.setMaxWidth(250);

        // Input fields for user's userName
        TextField userNameField = new TextField();
        userNameField.setPromptText("Enter userName");
        userNameField.setMaxWidth(250);

        // Input fields for user's Email
        TextField emailField = new TextField();
        emailField.setPromptText("Enter Email");
        emailField.setMaxWidth(250);

        // Input fields for user's Password
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter Password");
        passwordField.setMaxWidth(250);

        // Button used to create new account
        Button setupButton = new Button("Setup");

        // Label used to display to user any issues with entered values
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");

        setupButton.setOnAction(a -> {
            // Retrieve user input from text fields
            String firstName = firstNameField.getText();
            String lastName = lastNameField.getText();
            String userName = userNameField.getText();
            String email = emailField.getText();
            String password = passwordField.getText();

            // Display error if all fields are not populated
            if (firstName.isEmpty() || lastName.isEmpty() || userName.isEmpty() ||
                    email.isEmpty() || password.isEmpty()) {
                errorLabel.setText("Please fill in all fields");
            }

            // UserName Recognizer detects if valid userName is entered
            // Password Evaluator detects if valid password is entered
            String userNameIssues =
                    UserNameRecognizer.checkForValidUserName(userName);
            String passwordIssues =
                    PasswordEvaluator.evaluatePassword(password);
            String accountIssues =
                    String.format("Invalid User Name or Password.\n"
                            + "User Name Issues: %s.\n"
                            + "Password Issues: %s.\n"
                            , userNameIssues, passwordIssues);

            // If no issues with username or password, setup admin account.
            if ((userNameIssues == "") &&
                    (passwordIssues == "")) {
                try {
                    User user = new User(firstName, lastName, userName, email, password, "Admin ");
                    databaseHelper.register(user);
                    System.out.println("Administrator setup completed");

                    // Navigate to the login page following admin account creation.
                    new UserLoginPage(databaseHelper).show(primaryStage);
                } catch (SQLException e) {
                    System.err.println("Database error: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                errorLabel.setText(accountIssues);
                System.err.printf(accountIssues);
            }
        });

        VBox layout = new VBox(10, firstNameField, lastNameField, userNameField, emailField, passwordField, setupButton, errorLabel);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");

        primaryStage.setScene(new Scene(layout, 800, 400));
        primaryStage.setTitle("Administrator Setup");
        primaryStage.show();
    }
}
