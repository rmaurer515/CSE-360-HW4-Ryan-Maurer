package application;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import databasePart1.*;

/**
 * Displays the interface for students to submit a new question.
 * <p>
 * This page allows users to enter a question title and body, view similar threads
 * in real time, and submit the question to the database. It also includes error handling
 * for input validation and a logout option.
 */
public class AskAQuestionPage {

    /** Provides access to database operations. */
    private final DatabaseHelper databaseHelper;

    /** Represents the current user session. */
    private Session current;

    /** Stores validation error messages. */
    private String err;

    /**
     * Creates the AskAQuestionPage with access to the database and current session.
     *
     * @param databaseHelper helper used to store the question in the database
     * @param current the current user session
     */
    public AskAQuestionPage(DatabaseHelper databaseHelper, Session current) {
        this.databaseHelper = databaseHelper;
        this.current = current;
    }

    /**
     * Displays the question submission interface on the given stage.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>Text fields for question title and body</li>
     *   <li>A live-updating pane showing similar threads</li>
     *   <li>Validation and error messages</li>
     *   <li>Submit and logout buttons</li>
     * </ul>
     * If the input is valid, the question is saved and the user is redirected to the student home page.
     *
     * @param primaryStage the main window where the page will be shown
     */
    public void show(Stage primaryStage) {
        TextField questionTitle = new TextField();
        questionTitle.setPromptText("Enter Question Title");
        questionTitle.setMaxWidth(250);

        TextField askQuestion = new TextField();
        askQuestion.setPromptText("Enter your question");
        askQuestion.setMaxWidth(250);

        // Similar threads
        SimilarThreadsPane similar = new SimilarThreadsPane(databaseHelper, current);
        similar.bindTo(questionTitle);   // live updates

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");

        Button submitQuestion = new Button("Submit Question");
        submitQuestion.setOnAction(a -> {
            String title = questionTitle.getText();
            String text = askQuestion.getText();
            String student = current.getSessionUserName();

            err = InputTextEvaluator.evaluateInput(title);
            if (err == "") {
                err = InputTextEvaluator.evaluateInput(text);
                if (err == "") {
                    new Question(databaseHelper, title, text, student, current);
                    new StudentHomePage(databaseHelper).show(primaryStage, current);
                } else {
                    errorLabel.setText(err + " in question");
                }
            } else {
                errorLabel.setText(err + " in question title");
            }
        });

        Button logoutButton = new Button("Log Out");
        logoutButton.setOnAction(a -> new UserLoginPage(databaseHelper).show(primaryStage));

        VBox layout = new VBox(10);
        layout.setStyle("-fx-padding: 20; -fx-alignment: center;");
        layout.getChildren().addAll(
            questionTitle,
            similar.getNode(),
            askQuestion,
            errorLabel,
            submitQuestion,
            logoutButton
        );

        primaryStage.setScene(new Scene(layout, 800, 400));
        primaryStage.setTitle("Ask a Question");
        primaryStage.show();
    }
}
