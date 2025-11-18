package application;

/**
 * The User class represents a user entity in the system.
 * <p>
 * It contains the user's personal details, login credentials, role assignments,
 * and one-time password status used for account setup or recovery.
 */
public class User {

    /** The user's first name. */
    private String firstName;

    /** The user's last name. */
    private String lastName;

    /** The user's unique username. */
    private String userName;

    /** The user's email address. */
    private String email;

    /** The user's password. */
    private String password;

    /** The user's role(s), stored as a comma-separated string. */
    private String role;

    /** Indicates whether the user is using a one-time password. */
    private boolean isOneTimePass;

    /**
     * Constructs a new User object with the provided details.
     *
     * @param firstName the user's first name
     * @param lastName the user's last name
     * @param userName the user's unique username
     * @param email the user's email address
     * @param password the user's password
     * @param role the user's role(s)
     */
    public User(String firstName, String lastName, String userName,
                String email, String password, String role) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.userName = userName;
        this.email = email;
        this.password = password;
        this.role = role;
        this.isOneTimePass = false;
    }

    /**
     * Sets the user's role(s).
     *
     * @param role the new role(s) to assign
     */
    public void setRole(String role) {
        this.role = role;
    }

    /**
     * Updates the user's password.
     *
     * @param password the new password
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Sets the one-time password status for the user.
     *
     * @param isOneTimePass true if the password is temporary, false otherwise
     */
    public void setIsOneTimePass(boolean isOneTimePass) {
        this.isOneTimePass = isOneTimePass;
    }

    /** @return the user's first name */
    public String getFirstName() { return firstName; }

    /** @return the user's last name */
    public String getLastName() { return lastName; }

    /** @return the user's username */
    public String getUserName() { return userName; }

    /** @return the user's email address */
    public String getEmail() { return email; }

    /** @return the user's password */
    public String getPassword() { return password; }

    /** @return the user's role(s) */
    public String getRole() { return role; }

    /** @return true if the user is using a one-time password, false otherwise */
    public boolean getIsOneTimePass() { return isOneTimePass; }
}
