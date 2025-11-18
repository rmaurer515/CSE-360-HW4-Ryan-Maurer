package application;

import java.sql.SQLException;
import java.util.Optional;

import databasePart1.DatabaseHelper;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Represents the admin interface of the application.
 * <p>
 * This page allows the admin to:
 * <ul>
 *   <li>Generate invitation codes</li>
 *   <li>Modify user roles</li>
 *   <li>Change user passwords</li>
 *   <li>Delete users</li>
 *   <li>View all users in a table</li>
 *   <li>Log out</li>
 * </ul>
 * It also displays a welcome message and uses a shared database helper for all operations.
 */
public class AdminHomePage {

    /** Provides access to database operations. */
    private final DatabaseHelper databaseHelper;

    /**
     * Creates an admin home page with access to the database.
     *
     * @param databaseHelper the helper used for database interactions
     */
    public AdminHomePage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the admin interface on the given stage.
     * <p>
     * The interface includes buttons for generating invitation codes, editing roles,
     * changing passwords, deleting users, and logging out. It also shows a table of all users
     * and a welcome message.
     *
     * @param primaryStage the main window where the admin page will be shown
     * @param current the current session representing the logged-in admin
     * @throws SQLException if a database access error occurs
     */
    public void show(Stage primaryStage, Session current) throws SQLException {
        // "Invite" button for admin to generate invitation codes
        Button inviteCodeButton = new Button("Generate Invitation Code");

        // Label to display the generated invitation code
        Label inviteCodeLabel = new Label("");
        inviteCodeLabel.setStyle("-fx-font-size: 14px; -fx-font-style: italic;");

        inviteCodeButton.setOnAction(a -> {
            // Generate the invitation code using the databaseHelper and set it to the label
            String invitationCode = databaseHelper.generateInvitationCode();
            inviteCodeLabel.setText(invitationCode);
        });

        TextField userNameField = new TextField();
        userNameField.setPromptText("Enter Username to modify");
        userNameField.setMaxWidth(250);

        Button editButton = new Button("Edit Roles");
        editButton.setOnAction(a -> {
            String userName = userNameField.getText();
            if (databaseHelper.doesUserExist(userName)) {
                if (userName.equals(current.getSessionUserName())) {
                    new ChangeRoleSelfPage(databaseHelper).show(primaryStage, userName, current);
                } else {
                    new ChangeRolePage(databaseHelper).show(primaryStage, userName, current);
                }
            }
        });

        Button changeButton = new Button("Change Password");
        changeButton.setOnAction(a -> {
            String userName = userNameField.getText();
            if (databaseHelper.doesUserExist(userName)) {
                new SetUserPasswordPage(databaseHelper).show(primaryStage, userName, current);
            }
        });

        Button deleteButton = new Button("Delete User");
        deleteButton.setOnAction(a -> {
            String userName = userNameField.getText();
            if (databaseHelper.doesUserExist(userName)) {
                new DeleteUserPage(databaseHelper).show(primaryStage, userName, current);
            }
        });

        // Button to logout.
        Button logoutButton = new Button("Log Out");
        logoutButton.setOnAction(a -> {
            new UserLoginPage(databaseHelper).show(primaryStage);
        });

        MyTableView tableView = new MyTableView();
        ObservableList<User> userList = databaseHelper.getAllUsers();
        tableView.setItems(userList);

        VBox layout = new VBox(10, inviteCodeButton, inviteCodeLabel, userNameField, editButton,
                changeButton, deleteButton, logoutButton);

        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");
        layout.getChildren().add(tableView);

        // label to display the welcome message for the admin
        Label adminLabel = new Label("Hello, Admin!");
        adminLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        layout.getChildren().add(adminLabel);

        Scene adminScene = new Scene(layout, 800, 400);

        // Set the scene to primary stage
        primaryStage.setScene(adminScene);
        primaryStage.setTitle("Admin Page");
    }
}
