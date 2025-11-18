package application;

import java.util.*;
import java.util.stream.Collectors;

/**
 * A container class for managing a collection of Answer objects.
 * <p>
 * Provides methods to add answers, retrieve answers by question,
 * and sort answers by creation time.
 */
public class Answers {

    /** Internal list storing all answers. */
    private final List<Answer> answers = new ArrayList<>();

    /**
     * Adds a single Answer to the list.
     *
     * @param answer the Answer object to add
     */
    public void add(Answer answer) {
        answers.add(answer);
    }

    /**
     * Adds a collection of Answer objects to the list.
     *
     * @param allAnswers the collection of answers to add
     */
    public void addAll(Collection<Answer> allAnswers) {
        answers.addAll(allAnswers);
    }

    /**
     * Retrieves all answers for a specific question, sorted by creation time (oldest to newest).
     *
     * @param questionID the ID of the question to filter answers by
     * @return a list of answers for the given question, sorted by creation time
     */
    public List<Answer> byQuestionNewestFirst(int questionID) {
        return answers.stream()
                .filter(a -> a.getQuestionID() == questionID)
                .sorted(Comparator.comparing(Answer::getCreationTime))
                .collect(Collectors.toList());
    }

    /**
     * Retrieves all answers sorted by most recent first.
     * <p>
     * TODO: Enhance sorting to prioritize answers marked as "chosen" before sorting by time.
     *
     * @return a list of all answers sorted by newest first
     */
    public List<Answer> allNewestFirst() {
        return answers.stream()
                .sorted(Comparator.comparing(Answer::getCreationTime).reversed())
                .collect(Collectors.toList());
    }
}
