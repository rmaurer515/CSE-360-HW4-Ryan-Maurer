package application;

import java.util.*;
import java.util.stream.Collectors;

/**
 * A container class for managing a list of Question objects.
 * <p>
 * Provides methods to add questions, sort them by resolution status and creation time,
 * and search by title. This class is used to organize and retrieve questions efficiently
 * for display and filtering.
 */
public class Questions {

	private final List<Question> questions = new ArrayList<>();

	/**
	 * Adds a single Question to the internal list.
	 *
	 * @param question the Question to add
	 */
	public void add(Question question) {
		questions.add(question);
	}

	/**
	 * Adds a collection of Questions to the internal list.
	 *
	 * @param allQuestions the collection of Questions to add
	 */
	public void addAll(Collection<Question> allQuestions) {
		questions.addAll(allQuestions);
	}

	/**
	 * Returns all questions sorted by newest first, with unresolved questions shown before resolved ones.
	 * <p>
	 * Sorting logic:
	 * <ul>
	 *   <li>Unresolved questions appear before resolved ones</li>
	 *   <li>Within each group, questions are sorted by creation time (newest first)</li>
	 * </ul>
	 *
	 * @return a sorted list of questions
	 */
	public List<Question> allNewestFirst() {
	    return questions.stream()
	            .sorted(Comparator
        	            .comparing(Question::getIsResolved)  // False (unresolved) comes before True (resolved)
	                    .thenComparing(Comparator.comparing(Question::getCreatedAt).reversed()))
	            .collect(Collectors.toList());
	}

	/**
	 * Searches for questions whose titles contain the given search string (case-insensitive).
	 * <p>
	 * Results are sorted by creation time (newest first).
	 *
	 * @param search the search string to match against question titles
	 * @return a list of matching questions
	 */
	public List<Question> searchTitle(String search) {
		String a = search.toLowerCase();
		return questions.stream()
				.filter(x -> x.getTitle().toLowerCase().contains(a))
				.sorted(Comparator.comparing(Question::getCreatedAt).reversed())
				.collect(Collectors.toList());
	}
}
