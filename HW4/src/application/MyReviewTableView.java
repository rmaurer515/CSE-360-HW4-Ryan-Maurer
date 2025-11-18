package application;

import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.cell.PropertyValueFactory;


public class MyReviewTableView extends TableView<Review> {
    // Creates table with columns to view user account information and Roles
    // Creates link between Database and columns to pull information
    @SuppressWarnings("unchecked")
	public MyReviewTableView(){
        TableColumn<Review, Integer> col1 = new TableColumn<>("ID Number");        
        col1.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Review, String> col2 = new TableColumn<>("Reviewer");
        col2.setCellValueFactory(new PropertyValueFactory<>("reviewer"));

        TableColumn<Review, String> col3 = new TableColumn<>("Body");
        col3.setCellValueFactory(new PropertyValueFactory<>("body"));    
        
        this.getColumns().addAll(col1, col2, col3);
        this.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

           
}
