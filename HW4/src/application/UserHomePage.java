package application;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * The UserHomePage class displays a basic welcome interface for general users.
 * <p>
 * This page serves as a placeholder or fallback view for users who do not have a specific role-based homepage.
 * It includes a simple greeting and can be extended with additional functionality as needed.
 */
public class UserHomePage {

    /**
     * Displays the user home interface on the given stage.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>A centered welcome message</li>
     *   <li>Basic styling and layout</li>
     * </ul>
     *
     * @param primaryStage the main window where the page will be shown
     */
    public void show(Stage primaryStage) {
        VBox layout = new VBox();
        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

        // Label to display Hello user
        Label userLabel = new Label("Hello, User!");
        userLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        layout.getChildren().add(userLabel);
        Scene userScene = new Scene(layout, 800, 400);

        // Set the scene to primary stage
        primaryStage.setScene(userScene);
        primaryStage.setTitle("User Page");
    }
}
