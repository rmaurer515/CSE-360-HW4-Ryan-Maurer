package application;

import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * A custom TableView for displaying a list of Answer objects.
 * <p>
 * This table includes columns for:
 * <ul>
 *   <li>Answer ID (displayed as "Answer #")</li>
 *   <li>Answer text</li>
 *   <li>Requestor (student username)</li>
 * </ul>
 * It links each column to the corresponding property in the Answer class.
 * Additional columns (e.g., ifChosen) can be added later as needed.
 */
public class AnswersTableView extends TableView<Answer> {

    /**
     * Constructs the AnswersTableView and sets up its columns.
     * <p>
     * Each column is configured to pull data from the Answer class using
     * PropertyValueFactory. The table is set to resize columns automatically.
     */
    public AnswersTableView() {
        // Creates table with columns to view user account information and Roles
        // Creates link between Database and columns to pull information
        TableColumn<Answer, Integer> col1 = new TableColumn<>("Answer #");
        col1.setCellValueFactory(new PropertyValueFactory<>("ID"));

        TableColumn<Answer, String> col2 = new TableColumn<>("Answer text");
        col2.setCellValueFactory(new PropertyValueFactory<>("answer"));

        TableColumn<Answer, String> col3 = new TableColumn<>("Requestor");
        col3.setCellValueFactory(new PropertyValueFactory<>("student"));

        // TODO: add column for ifChosen when added to Answer class

        this.getColumns().addAll(col1, col3, col2);
        this.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }
}

