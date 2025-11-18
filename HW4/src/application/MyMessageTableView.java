package application;

import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * MyMessageTableView is a custom TableView for displaying Message objects.
 * <p>
 * It defines columns for key message attributes such as sender, recipient, timestamp,
 * reply relationships, and read status. Each column is linked to a corresponding property
 * in the Message class using PropertyValueFactory.
 */
public class MyMessageTableView extends TableView<Message> {

    /**
     * Constructs the message table and initializes its columns.
     * <p>
     * The columns include:
     * <ul>
     *   <li>ID Number – the unique message ID</li>
     *   <li>From – the sender's username</li>
     *   <li>To – the recipient's username</li>
     *   <li>Time Sent – the timestamp of the message</li>
     *   <li>Reply To (ID) – the ID of the message being replied to</li>
     *   <li>Related Question (ID) – the ID of the associated question</li>
     *   <li>Read – whether the message has been seen</li>
     * </ul>
     * The table uses constrained resize policy to evenly distribute column widths.
     */
    public MyMessageTableView() {
        TableColumn<Message, String> col1 = new TableColumn<>("ID Number");        
        col1.setCellValueFactory(new PropertyValueFactory<>("messageID"));

        TableColumn<Message, String> col2 = new TableColumn<>("From");
        col2.setCellValueFactory(new PropertyValueFactory<>("userFrom"));

        TableColumn<Message, String> col3 = new TableColumn<>("To");
        col3.setCellValueFactory(new PropertyValueFactory<>("userTo"));

        TableColumn<Message, String> col4 = new TableColumn<>("Time Sent");
        col4.setCellValueFactory(new PropertyValueFactory<>("timeSent"));

        TableColumn<Message, String> col5 = new TableColumn<>("Reply To (ID)");
        col5.setCellValueFactory(new PropertyValueFactory<>("replyToID"));

        TableColumn<Message, String> col6 = new TableColumn<>("Related Question (ID)");
        col5.setCellValueFactory(new PropertyValueFactory<>("questionID"));

        TableColumn<Message, String> col7 = new TableColumn<>("Read");
        col5.setCellValueFactory(new PropertyValueFactory<>("seen"));

        this.getColumns().addAll(col1, col2, col3, col4, col5, col6, col7);
        this.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }
}
