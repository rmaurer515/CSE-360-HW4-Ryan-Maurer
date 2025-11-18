package application;

import java.sql.SQLException;

import databasePart1.DatabaseHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Displays the instructor's home page interface.
 * <p>
 * This page allows instructors to:
 * <ul>
 *   <li>View all questions and answers</li>
 *   <li>Filter content by student username</li>
 *   <li>Approve reviewer requests</li>
 *   <li>Log out of the system</li>
 * </ul>
 * It includes validation for input and role-based filtering, and dynamically updates
 * the displayed tables based on the selected student.
 */
public class InstructorHomePage {

    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /** Table view for displaying questions. */
    QuestionsTableView questionsTableView = new QuestionsTableView();

    /** Container for all questions. */
    Questions questionList = new Questions();

    /** Table view for displaying answers. */
    AnswersTableView answersTableView = new AnswersTableView();

    /** Container for all answers. */
    Answers answerList = new Answers();

    /** Stores error messages. */
    private String err = "";

    /** Represents the current user session. */
    private Session current;

    /**
     * Creates the InstructorHomePage with access to the database.
     *
     * @param databaseHelper the helper used to retrieve and update data
     */
    public InstructorHomePage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the instructor interface on the given stage.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>A welcome message</li>
     *   <li>Buttons to approve reviewer requests and log out</li>
     *   <li>Text field and button to filter questions/answers by student</li>
     *   <li>Tables showing all or filtered questions and answers</li>
     * </ul>
     * Input is validated, and errors are displayed if the student username is invalid
     * or not associated with a student role.
     *
     * @param primaryStage the main window where the page will be shown
     * @param current the current session representing the logged-in instructor
     */
    public void show(Stage primaryStage, Session current) {

        this.current = current;

        Label userLabel = new Label("Hello, Instructor!");
        userLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-alignment: center;");

        Button logoutButton = new Button("Log Out");
        logoutButton.setOnAction(a -> new UserLoginPage(databaseHelper).show(primaryStage));

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px; -fx-alignment: center;");

        Label questionsLabel = new Label("Questions List");
        questionsLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center;");

        Label answersLabel = new Label("Answers List");
        answersLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center;");

        Label filterLabel = new Label("Type here to filter by Student");
        filterLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-alignment: center;");

        TextField filterQuestions = new TextField();
        filterQuestions.setPromptText("Enter Student Username");
        filterQuestions.setMaxWidth(250);

        Button approveRequestsButton = new Button("Approve Reviewer Requests");
        approveRequestsButton.setOnAction(a -> new ReviewerApprovalPage(databaseHelper).show(primaryStage, current));

        ObservableList<Question> allQuestions = FXCollections.observableArrayList();
        ObservableList<Answer> allAnswers = FXCollections.observableArrayList();
        try {
            questionList = databaseHelper.loadAllQuestions("defaultCase");
            allQuestions.setAll(questionList.allNewestFirst());
            answerList = databaseHelper.loadSelectAnswers("defaultCase");
            allAnswers.setAll(answerList.allNewestFirst());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        questionsTableView.setItems(allQuestions);
        questionsTableView.setMaxHeight(200);
        answersTableView.setItems(allAnswers);
        answersTableView.setMaxHeight(200);

        Button filterButton = new Button("Filter Student");
        filterButton.setOnAction(a -> {
            String studentUsername = filterQuestions.getText().trim();
            String err = InputTextEvaluator.evaluateInput(studentUsername);
            if (err.equals("")) {
                if (databaseHelper.doesUserExist(studentUsername)) {
                    if (databaseHelper.getUserRole(studentUsername).contains("Student")) {
                        try {
                            questionList = databaseHelper.loadSelectQuestions(studentUsername);
                            allQuestions.setAll(questionList.allNewestFirst());
                            answerList = databaseHelper.loadSelectAnswers(studentUsername);
                            allAnswers.setAll(answerList.allNewestFirst());
                        } catch (SQLException e) {
                            e.printStackTrace();
                            errorLabel.setText("Error loading questions");
                        }
                    } else {
                        errorLabel.setText("That User is not a current Student");
                    }
                } else {
                    errorLabel.setText("Please enter a valid UserName other than your own");
                }
            } else {
                errorLabel.setText(err);
            }
        });

        HBox filterLine = new HBox(3, filterLabel, filterQuestions, filterButton);
        filterLine.setStyle("-fx-alignment: center;");

        VBox layout = new VBox(10, approveRequestsButton, logoutButton);
        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

        VBox tables = new VBox(5, errorLabel, filterLine, questionsLabel, questionsTableView, answersLabel, answersTableView);
        tables.setStyle("-fx-alignment: center; -fx-padding: 20;");

        BorderPane root = new BorderPane();
        root.setTop(userLabel);
        root.setCenter(layout);
        root.setBottom(tables);

        BorderPane.setAlignment(userLabel, Pos.CENTER);
        BorderPane.setAlignment(tables, Pos.CENTER);

        primaryStage.setScene(new Scene(root, 800, 600));
        primaryStage.setTitle("Instructor Page");
        primaryStage.show();
    }
}
