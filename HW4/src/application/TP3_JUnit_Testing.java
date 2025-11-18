package application;

import static org.junit.jupiter.api.Assertions.*;


import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.*;
import databasePart1.DatabaseHelper;

class HW3_JUnit_Testing {
	
    private DatabaseHelper databaseHelper;
    private Session questionSession;
    private Session answerSession;
    private Session instructorSession;
    private String student = "student";
    private String reviewer = "reviewer";
    private String instructor = "instruct";

	
    @BeforeEach
    // Creates a database connection for student1 and student2 as at least two users are needed to test functionality
    void setUp() throws Exception {
    	databaseHelper = new DatabaseHelper();
    	databaseHelper.connectToDatabase();
        questionSession = new Session(student, "Student");
        answerSession = new Session(reviewer, "Student");
        instructorSession = new Session(instructor, "Instructor");
        
    }

    @AfterEach
    // Closes the connection to the database after each test is run
    void tearDown() throws Exception {
    	databaseHelper.closeConnection();
    }

    
    @Test
    // 1) Create an Answer
    void testCreateAnswer() throws Exception {
        // Creates a question which is needed for testing Answer
    	Question question = new Question(databaseHelper, "Question Title", "Question Body text", student, questionSession);
        int questionId = question.getQuestionID();
        assertTrue(questionId > 0, "Question ID should be assigned");

        // Creates an answer for testing
        Answer answer1 = new Answer(databaseHelper, questionId, "This is the first test answer.", reviewer,
                              LocalDateTime.now(), answerSession);

        Answer answer2 = new Answer(databaseHelper, questionId, "This is the second test answer.", reviewer,
                LocalDateTime.now(), answerSession);
        
        Answer answer3 = new Answer(databaseHelper, questionId, "This is the third test answer.", reviewer,
                LocalDateTime.now(), answerSession);
        

        // Test answer is created
        Answers allAnswers = databaseHelper.loadAllAnswers(questionId);
        int count = allAnswers.byQuestionNewestFirst(questionId).size();
        assertEquals(3, count, "Exactly three answers should be stored for this question");
        
        assertEquals("This is the first test answer.", answer1.getAnswer());
        assertEquals(reviewer, answer1.getStudent());
        assertEquals(questionId, answer1.getQuestionID());
        
        assertEquals("This is the second test answer.", answer2.getAnswer());
        assertEquals(reviewer, answer2.getStudent());
        assertEquals(questionId, answer2.getQuestionID());
        
        assertEquals("This is the third test answer.", answer3.getAnswer());
        assertEquals(reviewer, answer3.getStudent());
        assertEquals(questionId, answer3.getQuestionID());
    }
    
    // 2) Mark question resolved
    @Test
    void testMarkQuestionResolved() throws Exception {
    	// Creates a question which is needed for testing 
        Question question = new Question(databaseHelper, "Question Title", "Question Body text", student, questionSession);
        int questionId = question.getQuestionID();
        assertTrue(questionId > 0, "Question ID should be assigned");
        
        // Creates an answer which is needed for testing
        Answer answer = new Answer(databaseHelper, questionId, "Answer from student 1", reviewer, LocalDateTime.now(), answerSession);
        int answerID = answer.getID();
        
        // Marks question as resolved and lists test question as the resolving answer
        databaseHelper.markResolved(questionId, answerID);
        
        // Pulls questions related to student1, finds most recent question and verifies it is marked as resolved
        Questions all = databaseHelper.loadAllQuestions(student);
        Optional<Question> reloaded = all.allNewestFirst().stream()
                .filter(qq -> qq.getQuestionID() == questionId)
                .findFirst();
        assertTrue(reloaded.isPresent(), "Question not showing after reload");
        assertTrue(reloaded.get().getIsResolved(), "Question is not showing as resolved");
    }
    
    // 3) See number of unread answers
    @Test
    void testUnseenAnswerCount() throws Exception {
    	// Creates a question which is needed for testing
    	Question question = new Question(databaseHelper, "Question Title", "Question Body text", student, questionSession);
        int questionId = question.getQuestionID();
        assertTrue(questionId > 0, "Question ID should be assigned");

        // Initially, student1 has no unseen answers
        int unseen1 = databaseHelper.getUnseenAnswerCount(questionId, student);
        assertEquals(0, unseen1, "No unseen answers initially");

        
        // Creates three answers for testing
        Answer answer1 = new Answer(databaseHelper, questionId, "This is the first test answer.", reviewer,
                LocalDateTime.now(), answerSession);

        Answer answer2 = new Answer(databaseHelper, questionId, "This is the second test answer.", reviewer,
        		LocalDateTime.now(), answerSession);

        Answer answer3 = new Answer(databaseHelper, questionId, "This is the third test answer.", reviewer,
        		LocalDateTime.now(), answerSession);

        // Verify that answers appear as unseen for student1
        int unseen2 = databaseHelper.getUnseenAnswerCount(questionId, student);
        assertEquals(3, unseen2, "student does not have 3 unseen answers after student1 replies");

        // Mark answers as seen
        databaseHelper.markAnswersAsSeen(questionId, student);

        // Verify that answers now appear as seen for student
        int unseenAfterMark = databaseHelper.getUnseenAnswerCount(questionId, student);
        assertEquals(0, unseenAfterMark, "All answers should be marked seen");
    }
    
 // 4) Check if student can create and maintain a list of reviewers with different weights and trust values
    @Test
    void testUpdateReviewerSetting() throws Exception {
    	
    	// Creates and tests for student-reviewer relationship of trust: yes, rating: 5
    	databaseHelper.setReviewer(student, reviewer, true, 5);
        assertEquals(5, databaseHelper.getReviewRating(student, reviewer), "student-reviewer rating does not match.");
        assertTrue(databaseHelper.getReviewTrust(student, reviewer), "student-reviewer trust does not match.");
        
     // Creates and tests for student-reviewer relationship of trust: no, rating: 1
    	databaseHelper.setReviewer(student, reviewer, false, 1);
        assertEquals(1, databaseHelper.getReviewRating(student, reviewer), "student-reviewer rating does not match.");
        assertFalse(databaseHelper.getReviewTrust(student, reviewer), "student-reviewer trust does not match.");
        
     // Creates and tests for student-reviewer relationship of trust: yes, rating: 2
    	databaseHelper.setReviewer(student, reviewer, true, 2);
        assertEquals(2, databaseHelper.getReviewRating(student, reviewer), "student-reviewer rating does not match.");
        assertTrue(databaseHelper.getReviewTrust(student, reviewer), "student-reviewer trust does not match.");
    }

}

    

