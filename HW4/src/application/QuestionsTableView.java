package application;

import javafx.scene.control.TableView;
import java.sql.Timestamp;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * QuestionsTableView is a custom TableView for displaying Question objects.
 * <p>
 * It defines columns for key question attributes such as ID, title, requestor,
 * creation time, resolution status, unread answers, and private message badge.
 * Each column is linked to a corresponding property in the Question class using PropertyValueFactory.
 */
public class QuestionsTableView extends TableView<Question> {

    /**
     * Constructs the question table and initializes its columns.
     * <p>
     * The columns include:
     * <ul>
     *   <li>Question ID – the unique identifier of the question</li>
     *   <li>Question Title – the title text of the question</li>
     *   <li>Requestor – the student who asked the question</li>
     *   <li>Created At – the timestamp when the question was created</li>
     *   <li>Resolved? – whether the question has been marked as resolved</li>
     *   <li>Unread Answers – the number of unseen answers</li>
     *   <li>Private Messages – badge text indicating unread private messages</li>
     * </ul>
     * The table uses constrained resize policy to evenly distribute column widths.
     */
    public QuestionsTableView() {
        // Creates table with columns to view user account information and Roles
        // Creates link between Database and columns to pull information
        TableColumn<Question, Integer> col1 = new TableColumn<>("Question ID");
        col1.setCellValueFactory(new PropertyValueFactory<>("questionID"));

        TableColumn<Question, String> col2 = new TableColumn<>("Question Title");
        col2.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Question, String> col3 = new TableColumn<>("Requestor");
        col3.setCellValueFactory(new PropertyValueFactory<>("student"));

        TableColumn<Question, Timestamp> col4 = new TableColumn<>("Created At");
        col4.setCellValueFactory(new PropertyValueFactory<>("createdAt"));

        TableColumn<Question, Boolean> col5 = new TableColumn<>("Resolved?");
        col5.setCellValueFactory(new PropertyValueFactory<>("isResolved"));

        TableColumn<Question, Integer> col6 = new TableColumn<>("Unread Answers");
        col6.setCellValueFactory(new PropertyValueFactory<>("unseenAnswerCount"));

        TableColumn<Question, String> col7 = new TableColumn<>("Private Messages");
        col7.setCellValueFactory(new PropertyValueFactory<>("unreadMessageBadge"));

        this.getColumns().addAll(col1, col3, col2, col4, col5, col6, col7);
        this.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }
}
