package application;

import java.sql.SQLException;
import java.time.LocalDateTime;

import databasePart1.DatabaseHelper;

/**
 * Represents an answer submitted by a student for a specific question.
 * <p>
 * Each answer includes a unique ID, the question it belongs to, the student who submitted it,
 * the answer text, and the time it was created. Answers can also be numbered for display purposes.
 */
public class Answer {

    private int answerID;                      // This holds a unique identifier for the answer from the database
    private int answerNumber;                  // This holds the display number (1, 2, 3...) for this question
    private final int questionID;              // This holds the unique identifier for the question this answer pertains to
    private final String answer;               // This holds the answer itself
    private final String student;              // This holds the userName of the student providing an answer
    private final LocalDateTime createdAt;     // This holds the time the question is created for sorting purposes

    /**
     * Creates a new answer and stores it in the database.
     *
     * @param databaseHelper helper used to insert the answer into the database
     * @param questionID the ID of the question this answer is for
     * @param text the answer text provided by the student
     * @param student the username of the student submitting the answer
     * @param createdAt the timestamp when the answer was created (ignored in favor of current time)
     * @param current the current session (not used directly here)
     */
    public Answer(DatabaseHelper databaseHelper, int questionID, String text, String student, LocalDateTime createdAt, Session current) {
        this.questionID = questionID;
        this.answer = text;
        this.student = student;
        this.createdAt = LocalDateTime.now();

        try {
            this.answerID = databaseHelper.addAnswer(questionID, student, text);
            System.out.println("Answer added to database.");
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Creates an Answer object from existing data, typically retrieved from the database.
     *
     * @param answerID the unique ID of the answer
     * @param questionID the ID of the question this answer belongs to
     * @param student the username of the student who submitted the answer
     * @param answer the answer text
     * @param createdAt the timestamp when the answer was created
     */
    public Answer(int answerID, int questionID, String student, String answer, LocalDateTime createdAt) {
        this.answerID = answerID;
        this.questionID = questionID;
        this.answer = answer;
        this.student = student;
        this.createdAt = createdAt;
        this.answerNumber = 0;
    }

    /**
     * Returns the unique ID of the answer.
     *
     * @return the answer ID
     */
    public int getID() {
        return answerID;
    }

    /**
     * Returns the display number of the answer.
     *
     * @return the answer number
     */
    public int getAnswerNumber() {
        return answerNumber;
    }

    /**
     * Sets the display number for the answer.
     *
     * @param number the number to assign
     */
    public void setAnswerNumber(int number) {
        this.answerNumber = number;
    }

    /**
     * Returns the ID of the question this answer belongs to.
     *
     * @return the question ID
     */
    public int getQuestionID() {
        return questionID;
    }

    /**
     * Returns the answer text.
     *
     * @return the answer content
     */
    public String getAnswer() {
        return answer;
    }

    /**
     * Returns the username of the student who submitted the answer.
     *
     * @return the student username
     */
    public String getStudent() {
        return student;
    }

    /**
     * Returns the timestamp when the answer was created.
     *
     * @return the creation time
     */
    public LocalDateTime getCreationTime() {
        return createdAt;
    }
}
