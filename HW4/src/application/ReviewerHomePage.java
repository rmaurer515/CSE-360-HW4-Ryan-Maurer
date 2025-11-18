package application;

import databasePart1.DatabaseHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

/**
 * Displays the home page for reviewers.
 * <p>
 * Reviewers can view, create, update, and delete reviews for questions and answers.
 * The interface includes a table of existing reviews, input fields for new reviews,
 * and buttons for managing review actions. Validation and feedback are provided
 * for each operation.
 */
public class ReviewerHomePage {

    /** Helper for database operations. */
    private final DatabaseHelper databaseHelper;

    /**
     * Constructs the ReviewerHomePage with access to the database.
     *
     * @param databaseHelper the helper used to retrieve and manage reviews
     */
    public ReviewerHomePage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the reviewer interface on the given stage.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>A table showing existing reviews</li>
     *   <li>Fields to select target type and ID</li>
     *   <li>A text area for review content</li>
     *   <li>Buttons to create, update, delete, clear, and refresh reviews</li>
     *   <li>Validation and error feedback</li>
     * </ul>
     * Reviews are loaded from the database and updated dynamically.
     *
     * @param primaryStage the main window where the page will be shown
     * @param current the current session representing the logged-in reviewer
     */

    public void show(Stage primaryStage, Session current) {
        ObservableList<Review> reviewItems = FXCollections.observableArrayList();

        TableView<Review> reviewTable = new TableView<>(reviewItems);
        TableColumn<Review, Number> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Review, String> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("targetType"));

        TableColumn<Review, String> targetColumn = new TableColumn<>("Target");
        targetColumn.setCellValueFactory(new PropertyValueFactory<>("targetSummary"));

        TableColumn<Review, String> bodyColumn = new TableColumn<>("Review");
        bodyColumn.setCellValueFactory(new PropertyValueFactory<>("body"));

        TableColumn<Review, String> updatedColumn = new TableColumn<>("Updated");
        updatedColumn.setCellValueFactory(new PropertyValueFactory<>("updatedAtFormatted"));
        
        TableColumn<Review, Integer> countColumn = new TableColumn<>("# of Related Messages");
        countColumn.setCellValueFactory(new PropertyValueFactory<>("countMsgRelated"));

        reviewTable.getColumns().addAll(idColumn, typeColumn, targetColumn, bodyColumn, updatedColumn, countColumn);
        reviewTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        ChoiceBox<String> targetChoice = new ChoiceBox<>(FXCollections.observableArrayList("Question", "Answer"));
        targetChoice.getSelectionModel().selectFirst();

        TextField targetIdField = new TextField();
        targetIdField.setPromptText("Target ID");

        TextArea reviewBody = new TextArea();
        reviewBody.setPromptText("Enter review text");
        reviewBody.setWrapText(true);
        reviewBody.setPrefRowCount(4);

        Label messageLabel = new Label();
        messageLabel.setStyle("-fx-text-fill: red;");

        Button createButton = new Button("Create");
        Button updateButton = new Button("Update");
        Button deleteButton = new Button("Delete");
        Button clearButton = new Button("New Review");
        Button refreshButton = new Button("Refresh");
        Button messageButton = new Button("Private Messages");

        HBox targetRow = new HBox(10, new Label("Target:"), targetChoice, targetIdField);
        targetRow.setPadding(new Insets(10, 0, 0, 0));

        HBox actionRow = new HBox(10, createButton, updateButton, deleteButton, clearButton, refreshButton);
        actionRow.setPadding(new Insets(10, 0, 0, 0));

        Button logoutButton = new Button("Log Out");
        logoutButton.setOnAction(a -> new UserLoginPage(databaseHelper).show(primaryStage));

        Label headerLabel = new Label("Hello, " + current.getSessionUserName() + "!");
        headerLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label descriptionLabel = new Label("Create, view, update, and delete your reviews of questions and answers.");

        HBox headerRow = new HBox(10, headerLabel, logoutButton, messageButton);

        BorderPane layout = new BorderPane();
        VBox topBox = new VBox(5, headerRow, descriptionLabel);
        topBox.setPadding(new Insets(20));
        layout.setTop(topBox);

        VBox centerBox = new VBox(10, reviewTable, targetRow, reviewBody, actionRow, messageLabel);
        centerBox.setPadding(new Insets(0, 20, 20, 20));
        layout.setCenter(centerBox);

        Runnable refreshReviews = () -> {
            try {
                reviewItems.setAll(databaseHelper.loadReviewerReviews(current.getSessionUserName()));
            } catch (SQLException e) {
                messageLabel.setText("Unable to load reviews.");
                e.printStackTrace();
            }
        };

        refreshReviews.run();

        reviewTable.getSelectionModel().selectedItemProperty().addListener((obs, oldReview, newReview) -> {
            if (newReview != null) {
                targetChoice.setValue(newReview.getTargetType());
                targetChoice.setDisable(true);
                if ("Question".equalsIgnoreCase(newReview.getTargetType()) && newReview.getQuestionId() != null) {
                    targetIdField.setText(String.valueOf(newReview.getQuestionId()));
                } else if ("Answer".equalsIgnoreCase(newReview.getTargetType()) && newReview.getAnswerId() != null) {
                    targetIdField.setText(String.valueOf(newReview.getAnswerId()));
                } else {
                    targetIdField.clear();
                }
                targetIdField.setDisable(true);
                reviewBody.setText(newReview.getBody());
                messageLabel.setText("");
            } else {
                targetChoice.setDisable(false);
                targetIdField.setDisable(false);
                targetIdField.clear();
                reviewBody.clear();
            }
        });

        clearButton.setOnAction(e -> {
            reviewTable.getSelectionModel().clearSelection();
            messageLabel.setText("");
        });

        refreshButton.setOnAction(e -> refreshReviews.run());

        createButton.setOnAction(e -> {
            Review selected = reviewTable.getSelectionModel().getSelectedItem();
            if (selected != null) {
                reviewTable.getSelectionModel().clearSelection();
            }

            messageLabel.setStyle("-fx-text-fill: red;");
            String targetType = targetChoice.getValue();
            String targetIdText = targetIdField.getText().trim();
            String body = reviewBody.getText().trim();

            if (targetType == null) {
                messageLabel.setText("Select a target type.");
                return;
            }

            if (!targetIdText.matches("\\d+")) {
                messageLabel.setText("Enter a numeric target ID.");
                return;
            }

            if (body.isEmpty()) {
                messageLabel.setText("Review text cannot be empty.");
                return;
            }

            String validation = InputTextEvaluator.evaluateInput(body);
            if (!validation.isEmpty()) {
                messageLabel.setText(validation);
                return;
            }

            try {
                if ("Question".equalsIgnoreCase(targetType)) {
                    int questionId = Integer.parseInt(targetIdText);
                    if (!databaseHelper.doesQuestionExist(questionId)) {
                        messageLabel.setText("Question not found.");
                        return;
                    }
                    databaseHelper.createQuestionReview(current.getSessionUserName(), questionId, body, 0);
                } else {
                    int answerId = Integer.parseInt(targetIdText);
                    if (!databaseHelper.doesAnswerExist(answerId)) {
                        messageLabel.setText("Answer not found.");
                        return;
                    }
                    databaseHelper.createAnswerReview(current.getSessionUserName(), answerId, body, 0);
                }
                reviewBody.clear();
                targetIdField.clear();
                targetChoice.setDisable(false);
                targetIdField.setDisable(false);
                messageLabel.setStyle("-fx-text-fill: green;");
                messageLabel.setText("Review created.");
                refreshReviews.run();
            } catch (SQLException ex) {
                messageLabel.setStyle("-fx-text-fill: red;");
                messageLabel.setText("Unable to create review.");
                ex.printStackTrace();
            }
        });

        updateButton.setOnAction(e -> {
            Review selected = reviewTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                messageLabel.setStyle("-fx-text-fill: red;");
                messageLabel.setText("Select a review to update.");
                return;
            }

            messageLabel.setStyle("-fx-text-fill: red;");
            String body = reviewBody.getText().trim();
            if (body.isEmpty()) {
                messageLabel.setStyle("-fx-text-fill: red;");
                messageLabel.setText("Review text cannot be empty.");
                return;
            }

            String validation = InputTextEvaluator.evaluateInput(body);
            if (!validation.isEmpty()) {
                messageLabel.setStyle("-fx-text-fill: red;");
                messageLabel.setText(validation);
                return;
            }

            try {
                databaseHelper.updateReview(selected.getId(), current.getSessionUserName(), body, selected.getCountMsgRelated());
                messageLabel.setStyle("-fx-text-fill: green;");
                messageLabel.setText("Review updated.");
                refreshReviews.run();
            } catch (SQLException ex) {
                messageLabel.setStyle("-fx-text-fill: red;");
                messageLabel.setText("Unable to update review.");
                ex.printStackTrace();
            }
        });

        deleteButton.setOnAction(e -> {
            Review selected = reviewTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                messageLabel.setStyle("-fx-text-fill: red;");
                messageLabel.setText("Select a review to delete.");
                return;
            }

            messageLabel.setStyle("-fx-text-fill: red;");
            try {
                databaseHelper.deleteReview(selected.getId(), current.getSessionUserName());
                reviewTable.getSelectionModel().clearSelection();
                messageLabel.setStyle("-fx-text-fill: green;");
                messageLabel.setText("Review deleted.");
                refreshReviews.run();
            } catch (SQLException ex) {
                messageLabel.setStyle("-fx-text-fill: red;");
                messageLabel.setText("Unable to delete review.");
                ex.printStackTrace();
            }
        });
        
	    messageButton.setOnAction(a -> {
	    	new PrivateMessagePage(databaseHelper).show(primaryStage, current);
	    });

        Scene userScene = new Scene(layout, 900, 500);
        primaryStage.setScene(userScene);
        primaryStage.setTitle("Reviewer Page");
    }
}
