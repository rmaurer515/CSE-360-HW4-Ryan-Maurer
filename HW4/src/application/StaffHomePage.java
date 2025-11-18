package application;

import java.sql.SQLException;

import databasePart1.DatabaseHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * The StaffHomePage class displays a simple welcome interface for users with the Staff role.
 * <p>
 * It includes a greeting and a logout button that returns the user to the login page.
 */
public class StaffHomePage {
	
    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /** Table view for displaying questions. */
    QuestionsTableView questionsTableView = new QuestionsTableView();

    /** Container for all questions. */
    Questions questionList = new Questions();

    /** Table view for displaying answers. */
    AnswersTableView answersTableView = new AnswersTableView();
    
    ObservableList<Review> reviewItems = FXCollections.observableArrayList();
    TableView<Review> reviewTable = new TableView<>(reviewItems);

    /** Container for all answers. */
    Answers answerList = new Answers();

    /** Stores error messages. */
    private String err = "";

    /** Represents the current user session. */
    private Session current;

    /**
     * Constructs the StaffHomePage with access to the database.
     *
     * @param databaseHelper the helper used to manage navigation and session transitions
     */
    public StaffHomePage(DatabaseHelper databaseHelper) {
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

        Label userLabel = new Label("Hello, " + current.getSessionUserName() + "!");
        userLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-alignment: center;");

        Button logoutButton = new Button("Log Out");
        logoutButton.setOnAction(a -> new UserLoginPage(databaseHelper).show(primaryStage));
        
        // needs to be fully implemented
        Button viewReviewerButton = new Button("Reviewer Details");
        viewReviewerButton.setOnAction(a -> new ViewTrustPage(databaseHelper).show(primaryStage, current));

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px; -fx-alignment: center;");
        
        Button privateMessageButton = new Button("Private Messages");
        privateMessageButton.setOnAction(a -> {
	    	new PrivateMessagePage(databaseHelper).show(primaryStage, current);
	    });
        
        // needs to be fully implemented
        Button allMessages = new Button("Personal Messages");
        allMessages.setOnAction(a -> {
	    	new PrivateMessagePage(databaseHelper).show(primaryStage, current);
	    });
        
        Label questionsLabel = new Label("Questions List");
        questionsLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center;");

        Label answersLabel = new Label("Answers List");
        answersLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center;");
        
        Label reviewsLabel = new Label("Reviews List");
        reviewsLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-alignment: center;");

        Label filterLabel = new Label("Type here to filter by Username");
        filterLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-alignment: center;");

        TextField filterQuestions = new TextField();
        filterQuestions.setPromptText("Enter Student Username");
        filterQuestions.setMaxWidth(250);

        
        TableColumn<Review, Number> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        TableColumn<Review, Integer> reviewer = new TableColumn<>("Reviewer");
        reviewer.setCellValueFactory(new PropertyValueFactory<>("reviewer"));
        TableColumn<Review, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("targetType"));
        TableColumn<Review, String> targetColumn = new TableColumn<>("Target");
        targetColumn.setCellValueFactory(new PropertyValueFactory<>("targetSummary"));
        TableColumn<Review, String> bodyColumn = new TableColumn<>("Review");
        bodyColumn.setCellValueFactory(new PropertyValueFactory<>("body"));
        TableColumn<Review, String> updatedColumn = new TableColumn<>("Updated");
        updatedColumn.setCellValueFactory(new PropertyValueFactory<>("updatedAtFormatted"));

        reviewTable.getColumns().addAll(idColumn, reviewer, typeColumn, targetColumn, bodyColumn, updatedColumn);
        reviewTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        
        ObservableList<Question> allQuestions = FXCollections.observableArrayList();
        ObservableList<Answer> allAnswers = FXCollections.observableArrayList();
        try {
            questionList = databaseHelper.loadAllQuestions("defaultCase");
            allQuestions.setAll(questionList.allNewestFirst());
            answerList = databaseHelper.loadSelectAnswers("defaultCase");
            allAnswers.setAll(answerList.allNewestFirst());
            reviewItems.setAll(databaseHelper.loadReviewerReviews("defaultCase"));
        } catch (SQLException e) {
            e.printStackTrace();
        }
        questionsTableView.setItems(allQuestions);
        questionsTableView.setMaxHeight(200);
        answersTableView.setItems(allAnswers);
        answersTableView.setMaxHeight(200);
        reviewTable.setMaxHeight(200);

        

        
        Button filterButton = new Button("Filter User");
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
                            reviewItems.setAll(databaseHelper.loadReviewerReviews(studentUsername));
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
        
        Button unfilterButton = new Button ("Unfilter");
        unfilterButton.setOnAction(a -> {
        	new StaffHomePage(databaseHelper).show(primaryStage, current);
        });
        

        HBox filterLine = new HBox(3, filterLabel, filterQuestions, filterButton, unfilterButton);
        filterLine.setStyle("-fx-alignment: center;");

        VBox layout = new VBox(10, privateMessageButton, logoutButton);
        layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

        VBox tables = new VBox(5, errorLabel, filterLine, questionsLabel, questionsTableView, answersLabel, answersTableView, reviewsLabel, reviewTable);
        tables.setStyle("-fx-alignment: center; -fx-padding: 20;");

        BorderPane root = new BorderPane();
        root.setTop(userLabel);
        root.setCenter(layout);
        root.setBottom(tables);

        BorderPane.setAlignment(userLabel, Pos.CENTER);
        BorderPane.setAlignment(tables, Pos.CENTER);

        primaryStage.setScene(new Scene(root, 800, 900));
        primaryStage.setTitle("Staff Page");
        primaryStage.show();
    }
}
