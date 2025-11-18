package application;

/**
 * A utility class for validating general text input.
 * <p>
 * This class checks whether a given input string contains only allowed characters:
 * letters, digits, and common punctuation. It flags any illegal characters and
 * returns an appropriate error message.
 * <p>
 * Adapted from the original PasswordEvaluator logic to support broader input validation.
 */
public class InputTextEvaluator {

    /** The error message text generated during validation. */
    public static String inputErrorMessage = "";

    /** The input string being evaluated. */
    public static String inputCheck = "";

    /** Flag indicating whether an illegal character was found. */
    public static boolean foundOtherChar = false;

    /** The input line being processed. */
    private static String inputLine = "";

    /** The current character being evaluated. */
    private static char currentChar;

    /** The index of the current character in the input. */
    private static int currentCharNdx;

    /** Flag indicating whether the validation loop is still running. */
    private static boolean running;

    /**
     * Evaluates the given input string for illegal characters.
     * <p>
     * Acceptable characters include:
     * <ul>
     *   <li>Uppercase and lowercase letters (A–Z, a–z)</li>
     *   <li>Digits (0–9)</li>
     *   <li>Common punctuation and whitespace (~`!@#$%^&*'()_-+{}[]|:,.?/ )</li>
     * </ul>
     * If the input is empty or contains any other characters, an error message is returned.
     *
     * @param input the string to validate
     * @return an error message if invalid characters are found, or an empty string if valid
     */
    public static String evaluateInput(String input) {
        // The following are the local variable used to perform the validation
        inputErrorMessage = "";
        inputLine = input;                  // Save the reference to the input line as a global
        currentCharNdx = 0;                 // The index of the current character

        if (input.length() <= 0) return "*** Error *** The input is empty!";

        // The input is not empty, so we can access the first character
        currentChar = input.charAt(0);      // The current character from the above indexed position

        // The Directed Graph simulation continues until the end of the input is reached or at some 
        // state the current character does not match any valid transition to a next state

        inputCheck = input;                 // Save a copy of the input
        foundOtherChar = false;            // Reset the Boolean flag
        running = true;                    // Start the loop

        // The Directed Graph simulation continues until the end of the input is reached or at some 
        // state the current character does not match any valid transition
        while (running) {
            // The cascading if statement sequentially tries the current character against all of the
            // valid transitions
            if (currentChar >= 'A' && currentChar <= 'Z') {
            } else if (currentChar >= 'a' && currentChar <= 'z') {
            } else if (currentChar >= '0' && currentChar <= '9') {
            } else if ("~`!@#$%^&*'()_-+{}[]|:,.?/ ".indexOf(currentChar) >= 0) {
            } else {
                foundOtherChar = true;
                return "Illegal character has been found";
            }

            // Go to the next character if there is one
            currentCharNdx++;
            if (currentCharNdx >= inputLine.length())
                running = false;
            else
                currentChar = input.charAt(currentCharNdx);
        }

        String errMessage = "";

        // Error if Illegal character is found
        if (foundOtherChar)
            errMessage += "Illegal character found;";

        if (errMessage == "")
            return "";

        return errMessage;
    }
}
