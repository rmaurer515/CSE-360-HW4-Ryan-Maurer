package application;

import databasePart1.DatabaseHelper;
import application.User;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

/**
 * This page allows instructors to approve reviewer requests from students.
 * <p>
 * Displays a list of pending reviewer requests and provides an interface
 * for instructors to approve each request individually. Once approved,
 * the user's role is updated in the database and the page refreshes.
 */
public class ReviewerApprovalPage {

    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /**
     * Constructs the ReviewerApprovalPage with access to the database.
     *
     * @param databaseHelper the helper used to retrieve and update reviewer requests
     */
    public ReviewerApprovalPage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the reviewer approval interface on the given stage.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>A title label</li>
     *   <li>A list of pending reviewer requests</li>
     *   <li>An "Approve" button for each request</li>
     *   <li>A "Back" button to return to the instructor home page</li>
     * </ul>
     * If no requests are found, a message is shown instead.
     *
     * @param primaryStage the main window where the page will be shown
     * @param current the current session representing the logged-in instructor
     */
    public void show(Stage primaryStage, Session current) {
        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");

        Label title = new Label("Pending Reviewer Requests");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        layout.getChildren().add(title);

        // Get all users who have requested reviewer status
        List<User> requests = databaseHelper.getReviewerRequests();

        if (requests.isEmpty()) {
            layout.getChildren().add(new Label("No pending requests."));
        } else {
            // For each request, display user info and an approve button
            for (User user : requests) {
                Label info = new Label(user.getFirstName() + " " + user.getLastName() + " (" + user.getUserName() + ")");
                Button approveButton = new Button("Approve");

                // When approved, update the database and refresh the page
                approveButton.setOnAction(e -> {
                    databaseHelper.approveReviewer(user.getUserName());
                    show(primaryStage, current); // refresh the page
                });

                VBox entry = new VBox(5, info, approveButton);
                entry.setStyle("-fx-border-color: gray; -fx-padding: 10;");
                layout.getChildren().add(entry);
            }
        }

        // Button to return to the instructor home page
        Button backButton = new Button("Back");
        backButton.setOnAction(e -> new InstructorHomePage(databaseHelper).show(primaryStage, current));
        layout.getChildren().add(backButton);

        Scene scene = new Scene(layout, 800, 400);
        primaryStage.setScene(scene);
        primaryStage.setTitle("Approve Reviewer Requests");
    }
}
