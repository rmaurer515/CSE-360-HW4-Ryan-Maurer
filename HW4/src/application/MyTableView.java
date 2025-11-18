package application;

import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * MyTableView is a custom TableView for displaying User objects.
 * <p>
 * It defines columns for user account details including first name, last name,
 * username, email, and roles. Each column is linked to a corresponding property
 * in the User class using PropertyValueFactory.
 */
public class MyTableView extends TableView<User> {

    /**
     * Constructs the user table and initializes its columns.
     * <p>
     * The columns include:
     * <ul>
     *   <li>First Name – the user's first name</li>
     *   <li>Last Name – the user's last name</li>
     *   <li>Username – the user's login name</li>
     *   <li>Email – the user's email address</li>
     *   <li>Roles – the user's assigned roles</li>
     * </ul>
     * The table uses constrained resize policy to evenly distribute column widths.
     */
    public MyTableView() {
        // Creates table with columns to view user account information and Roles
        // Creates link between Database and columns to pull information
        TableColumn<User, String> col1 = new TableColumn<>("First Name");
        col1.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        TableColumn<User, String> col2 = new TableColumn<>("Last Name");
        col2.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        TableColumn<User, String> col3 = new TableColumn<>("Username");
        col3.setCellValueFactory(new PropertyValueFactory<>("userName"));

        TableColumn<User, String> col4 = new TableColumn<>("Email");
        col4.setCellValueFactory(new PropertyValueFactory<>("email"));

        TableColumn<User, String> col5 = new TableColumn<>("Roles");
        col5.setCellValueFactory(new PropertyValueFactory<>("role"));

        this.getColumns().addAll(col1, col2, col3, col4, col5);
        this.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }
}
