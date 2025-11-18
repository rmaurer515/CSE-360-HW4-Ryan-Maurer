package application;

import java.sql.SQLException;

import databasePart1.DatabaseHelper;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * This page allows a student to update their preferences for a specific reviewer.
 * <p>
 * The student can mark the reviewer as trusted and assign a rating from 1 to 5.
 * Existing preferences are preloaded from the database and reflected in the UI.
 */
public class ReviewerUpdatePage {

    /** Helper for database operations. */
	private final DatabaseHelper databaseHelper;

    /** Trusted flag with default value of false. */
	Boolean trusted = false;

    /** Rating value with default of 3. */
	int rating = 3;

    /**
     * Constructs the ReviewerUpdatePage with access to the database.
     *
     * @param databaseHelper the helper used to retrieve and update reviewer preferences
     */
    public ReviewerUpdatePage(DatabaseHelper databaseHelper) {
        this.databaseHelper = databaseHelper;
    }

    /**
     * Displays the reviewer preference interface on the given stage.
     * <p>
     * The interface includes:
     * <ul>
     *   <li>A checkbox to mark the reviewer as trusted</li>
     *   <li>Radio buttons to select a rating from 1 to 5</li>
     *   <li>An OK button to save preferences and return to the student home page</li>
     * </ul>
     * Existing preferences are loaded from the database and pre-selected.
     *
     * @param primaryStage the main window where the page will be shown
     * @param reviewer the username of the reviewer being evaluated
     * @param current the current session representing the logged-in student
     */
    public void show(Stage primaryStage, String reviewer, Session current) {
   		try {
   	   		rating = databaseHelper.getReviewRating(current.getSessionUserName(), reviewer);
   	   		trusted = databaseHelper.getReviewTrust(current.getSessionUserName(), reviewer);
   		} catch (SQLException e) {
			e.printStackTrace();
		}

   		Label header = new Label("Please enter preferences for: " + reviewer);
   		header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

   		// Checkbox with pre-selection option for if the reviewer is a trusted reviewer
   		CheckBox trustedCheck = new CheckBox();
   		trustedCheck.setText("Is this Reviewer trusted?");
   		trustedCheck.setSelected(trusted);

   		// Radio buttons and toggle group to ensure unique pre-defined rating selection
   		ToggleGroup ratings = new ToggleGroup();
   		RadioButton r1 = new RadioButton("1");
   		RadioButton r2 = new RadioButton("2");
   		RadioButton r3 = new RadioButton("3");
   		RadioButton r4 = new RadioButton("4");
   		RadioButton r5 = new RadioButton("5");
   		r1.setToggleGroup(ratings);
   		r2.setToggleGroup(ratings);
   		r3.setToggleGroup(ratings);
   		r4.setToggleGroup(ratings);
   		r5.setToggleGroup(ratings);

   		// Button to trigger update for rating and trusted selection
   		Button okButton = new Button("OK");
   		okButton.setOnAction(a -> {
   			int chosenRating = 3;
   			boolean trust = false;
   			if (trustedCheck.isSelected()) { trust = true; }
   			if (r1.isSelected()) { chosenRating = 1; }
   			if (r2.isSelected()) { chosenRating = 2; }
   			if (r3.isSelected()) { chosenRating = 3; }
   			if (r4.isSelected()) { chosenRating = 4; }
   			if (r5.isSelected()) { chosenRating = 5; }
   			try {
   				databaseHelper.setReviewer(current.getSessionUserName(), reviewer, trust, chosenRating);
				new StudentHomePage(databaseHelper).show(primaryStage, current);
			} catch (SQLException e) {
				e.printStackTrace();
			}
   		});

   		selectRadio(rating, r1, r2, r3, r4, r5);

	    VBox layout = new VBox(10, header, trustedCheck, r1, r2, r3, r4, r5, okButton);
	    layout.setStyle("-fx-alignment: center; -fx-padding: 20;");

	    Scene userScene = new Scene(layout, 800, 400);

	    // Set the scene to primary stage
	    primaryStage.setScene(userScene);
	    primaryStage.setTitle("Update Reviewer Preferences Page");
    }

    /**
     * Helper method to pre-select the radio button corresponding to the current rating.
     *
     * @param rating the rating value to select
     * @param r1 radio button for rating 1
     * @param r2 radio button for rating 2
     * @param r3 radio button for rating 3
     * @param r4 radio button for rating 4
     * @param r5 radio button for rating 5
     */
	private void selectRadio(int rating, RadioButton r1, RadioButton r2, RadioButton r3, RadioButton r4, RadioButton r5) {
   		switch (rating) {
   			case 1 -> r1.setSelected(true);
   			case 2 -> r2.setSelected(true);
   			case 3 -> r3.setSelected(true);
   			case 4 -> r4.setSelected(true);
   			case 5 -> r5.setSelected(true);
   			default -> r3.setSelected(true);
   		}
   	}
}


