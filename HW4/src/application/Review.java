package application;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a review submitted by a reviewer for either a question or an answer.
 * <p>
 * A Review includes metadata such as reviewer identity, target type, associated IDs,
 * preview content, full body text, and timestamp. It supports formatted summaries
 * for display and sorting.
 */
public class Review {

    private int id;
    private String reviewer;
    private String targetType;
    private Integer questionId;
    private Integer answerId;
    private Integer answerQuestionId;
    private String targetTitle;
    private String answerPreview;
    private String body;
    private LocalDateTime updatedAt;
    private Integer countMsgRelated;

    /**
     * Constructs a Review with all relevant metadata.
     *
     * @param id the unique review ID
     * @param reviewer the username of the reviewer
     * @param targetType the type of item being reviewed ("Question" or "Answer")
     * @param questionId the ID of the question being reviewed (if applicable)
     * @param answerId the ID of the answer being reviewed (if applicable)
     * @param answerQuestionId the ID of the question associated with the answer
     * @param targetTitle the title of the question (if applicable)
     * @param answerPreview a preview of the answer text (if applicable)
     * @param body the full review content
     * @param updatedAt the timestamp when the review was last updated
     */
    public Review(int id,
                  String reviewer,
                  String targetType,
                  Integer questionId,
                  Integer answerId,
                  Integer answerQuestionId,
                  String targetTitle,
                  String answerPreview,
                  String body,
                  LocalDateTime updatedAt,
                  Integer countMsgRelated) {
        this.id = id;
        this.reviewer = reviewer;
        this.targetType = targetType;
        this.questionId = questionId;
        this.answerId = answerId;
        this.answerQuestionId = answerQuestionId;
        this.targetTitle = targetTitle;
        this.answerPreview = answerPreview;
        this.body = body;
        this.updatedAt = updatedAt;
        this.countMsgRelated = countMsgRelated;
    }
    
    /**
     * Constructs a Review with all relevant metadata.
     *
     * @param id the unique review ID
     * @param reviewer the username of the reviewer
     * @param questionId the ID of the question being reviewed (if applicable)
     * @param answerId the ID of the answer being reviewed (if applicable)
     * @param targetTitle the title of the question (if applicable)
     * @param updatedAt the timestamp when the review was last updated
     * @param countMsgRelated the number of messages related to the review
     */
    
    public Review(int id, String reviewer, Integer questionId, 
    		Integer answerId, String body, LocalDateTime updatedAt, Integer countMsgRelated) {
  this.id = id;
  this.reviewer = reviewer;
  this.questionId = questionId;
  this.answerId = answerId;
  this.body = body;
  this.updatedAt = updatedAt;
  this.countMsgRelated = countMsgRelated;
    }

    /** @return the unique review ID */
    public int getId() {
        return id;
    }

    /** @return the username of the reviewer */
    public String getReviewer() {
        return reviewer;
    }

    /** @return the type of item being reviewed ("Question" or "Answer") */
    public String getTargetType() {
        return targetType;
    }

    /** @return the ID of the question being reviewed (if applicable) */
    public Integer getQuestionId() {
        return questionId;
    }

    /** @return the ID of the answer being reviewed (if applicable) */
    public Integer getAnswerId() {
        return answerId;
    }

    /** @return the ID of the question associated with the answer */
    public Integer getAnswerQuestionId() {
        return answerQuestionId;
    }

    /** @return the full review content */
    public String getBody() {
        return body;
    }

    /** @return the timestamp when the review was last updated */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public Integer getCountMsgRelated() {
    	return countMsgRelated;
    }

    /**
     * Generates a formatted summary of the review target.
     * <p>
     * For questions: "Question #ID: Title"<br>
     * For answers: "Answer #ID (Q#questionID): Preview"
     *
     * @return a summary string describing the review target
     */
    public String getTargetSummary() {
        if ("Question".equalsIgnoreCase(targetType) && questionId != null) {
            String title = targetTitle == null ? "" : targetTitle;
            return "Question #" + questionId + ": " + title;
        }
        if ("Answer".equalsIgnoreCase(targetType) && answerId != null) {
            String preview = answerPreview == null ? "" : answerPreview;
            String questionReference = answerQuestionId == null ? "" : " (Q#" + answerQuestionId + ")";
            if (preview.length() > 60) {
                preview = preview.substring(0, 57) + "...";
            }
            return "Answer #" + answerId + questionReference + ": " + preview;
        }
        return targetType;
    }

    /**
     * Formats the updated timestamp as a readable string.
     *
     * @return the formatted timestamp (e.g., "2025-11-11 11:11")
     */
    public String getUpdatedAtFormatted() {
        if (updatedAt == null) {
            return "";
        }
        return updatedAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}
