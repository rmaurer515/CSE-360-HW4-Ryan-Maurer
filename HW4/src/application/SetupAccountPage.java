package application;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

import databasePart1.*;

/**
 * SetupAccountPage class handles the account setup process for new users.
 * Users provide their userName, password, and a valid invitation code to register.
 */
public class SetupAccountPage {
	
    private final DatabaseHelper databaseHelper;
    // DatabaseHelper to handle database operations.
    public SetupAccountPage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the Setup Account page in the provided stage.
     * @param primaryStage The primary stage where the scene will be displayed.
     */
    public void show(Stage primaryStage) {
    	// Input fields for userName, password, and invitation code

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

        // Input fields for user's Email"
        TextField emailField = new TextField();
        emailField.setPromptText("Enter Email");
        emailField.setMaxWidth(250);

        // Input fields for user's Password
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter Password");
        passwordField.setMaxWidth(250);

        // Input fields for user's Invitation Code
        TextField inviteCodeField = new TextField();
        inviteCodeField.setPromptText("Enter InvitationCode");
        inviteCodeField.setMaxWidth(250);
        
        // Label to display error messages for invalid input or registration issues
        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");
        

        Button setupButton = new Button("Setup");
        
        // Button to go back to student home page
        Button backButton = new Button("Go Back");
        backButton.setOnAction(a -> {
			new SetupLoginSelectionPage(databaseHelper).show(primaryStage);
		});
        
        setupButton.setOnAction(a -> {
        	// Retrieve user input from text fields
        	String firstName = firstNameField.getText();
        	String lastName = lastNameField.getText();
        	String userName = userNameField.getText();
            String email = emailField.getText();
            String password = passwordField.getText();
            String code = inviteCodeField.getText();

            // Display error if all fields are not populated
            if(firstName.isEmpty() || lastName.isEmpty() || userName.isEmpty() || 
            		email.isEmpty() || password.isEmpty() || code.isEmpty()) {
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
            
            try {
            	// Check if the user already exists
            	if(!databaseHelper.doesUserExist(userName)) {
            		
            		//Check if issues with User Name or Password
            		if((userNameIssues == "") &&
            		   (passwordIssues == "")) {
            			// Validate the invitation code
                		if(databaseHelper.validateInvitationCode(code)) {
            				// Create a new user and register them in the database
            				User user=new User(firstName, lastName, userName, email, password, "");
		                databaseHelper.register(user);
		                
		                // Navigate to the Login Page
		                new UserLoginPage(databaseHelper).show(primaryStage);
            			}
            			else {
            				errorLabel.setText("Please enter a valid invitation code");
            			}
            		}
            		else {
            			errorLabel.setText(accountIssues);
            		}
            	}
            	else {
            		errorLabel.setText("This User Name is taken!!.. Please use another to setup an account");
            	}
            	
            } catch (SQLException e) {
                System.err.println("Database error: " + e.getMessage());
                e.printStackTrace();
            }
        });

        VBox layout = new VBox(10, firstNameField, lastNameField, userNameField, emailField, passwordField, inviteCodeField, setupButton, backButton);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
        layout.getChildren().addAll( errorLabel);

        primaryStage.setScene(new Scene(layout, 800, 400));
        primaryStage.setTitle("Account Setup");
        primaryStage.show();
    }
}
