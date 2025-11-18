package application;

import java.sql.Timestamp;

/**
 * Represents a message exchanged between users.
 * <p>
 * A message may be associated with a question, may be a reply to another message,
 * and includes metadata such as sender, recipient, timestamp, and read status.
 */
public class Message {

    private String userFrom;
    private String userTo;
    private String messageBody;
    private int messageID;
    private int replyToID;
    private int questionID;
    private int reviewID;
    private Timestamp timeSent;
    private boolean seen = false;

    /** Default constructor for empty message initialization. */
    public Message() {}

    /**
     * Creates a message linked to a specific question.
     *
     * @param userFrom the sender's username
     * @param userTo the recipient's username
     * @param messageBody the content of the message
     * @param questionID the ID of the related question
     */
    public Message(String userFrom, String userTo, String messageBody, int questionID) {
        this.userFrom = userFrom;
        this.userTo = userTo;
        this.messageBody = messageBody;
        this.questionID = questionID;
    }

    /**
     * Creates a reply message linked to a specific question and another message.
     *
     * @param userFrom the sender's username
     * @param userTo the recipient's username
     * @param messageBody the content of the message
     * @param questionID the ID of the related question
     * @param replyToID the ID of the message being replied to
     */
    public Message(String userFrom, String userTo, String messageBody, int questionID, int replyToID) {
        this.userFrom = userFrom;
        this.userTo = userTo;
        this.messageBody = messageBody;
        this.questionID = questionID;
        this.replyToID = replyToID;
    }

    /**
     * Creates a message without an associated question.
     *
     * @param userFrom the sender's username
     * @param userTo the recipient's username
     * @param messageBody the content of the message
     */
    public Message(String userFrom, String userTo, String messageBody) {
        this.userFrom = userFrom;
        this.userTo = userTo;
        this.messageBody = messageBody;
    }

    /**
     * Creates a reply message without an associated question.
     *
     * @param userFrom the sender's username
     * @param userTo the recipient's username
     * @param replyToID the ID of the message being replied to
     * @param messageBody the content of the message
     */
    public Message(String userFrom, String userTo, int replyToID, String messageBody) {
        this.userFrom = userFrom;
        this.userTo = userTo;
        this.messageBody = messageBody;
        this.replyToID = replyToID;
    }
    
	//Creates a message which refers to the applicable reviewID
	public Message(String userFrom, int reviewID, String userTo, String messageBody) { 
		this.userFrom = userFrom;
		this.userTo = userTo;
		this.messageBody = messageBody;
		this.reviewID = reviewID;
	}
    
	//Creates a message reply which refers to the applicable reviewID
	public Message(String userFrom, String userTo, int reviewID, String messageBody, int replyToID) {
		this.userFrom = userFrom;
		this.userTo = userTo;
		this.messageBody = messageBody;
		this.reviewID = reviewID;
		this.replyToID = replyToID;
	}

    /**
     * Creates a message object from database records.
     *
     * @param messageID the unique ID of the message
     * @param userTo the recipient's username
     * @param userFrom the sender's username
     * @param timeSent the timestamp when the message was sent
     * @param replyToID the ID of the message being replied to
     * @param questionID the ID of the related question
     * @param seen whether the message has been read
     */
    public Message(int messageID, String userTo, String userFrom, Timestamp timeSent,
                   int replyToID, int questionID, boolean seen) {
        this.messageID = messageID;
        this.userTo = userTo;
        this.userFrom = userFrom;
        this.timeSent = timeSent;
        this.replyToID = replyToID;
        this.questionID = questionID;
        this.seen = seen;
    }
    
	//Used by database in list creation
	public Message(int messageID, String userTo, String userFrom, Timestamp timeSent, 
			int replyToID, int questionID, int reviewID, boolean seen) {
		this.messageID = messageID;
		this.userTo = userTo;
		this.userFrom = userFrom;
		this.timeSent = timeSent;
		this.replyToID = replyToID;
		this.questionID = questionID;
		this.seen = seen;
	}

    /** @return the sender's username */
    public String getUserFrom() { return userFrom; }

    /** @return the recipient's username */
    public String getUserTo() { return userTo; }

    /** @return the unique ID of the message */
    public int getMessageID() { return messageID; }

    /** @return the timestamp when the message was sent */
    public Timestamp getTimeSent() { return timeSent; }

    /** @return the ID of the message this one replies to */
    public int getReplyToID() { return replyToID; }

    /** @return the ID of the associated question */
    public int getQuestionID() { return questionID; }
    
    public int getReviewID() {return questionID;}

    /** @return true if the message has been seen, false otherwise */
    public boolean getSeen() { return seen; }
}
