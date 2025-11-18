package application;

import java.util.Set;

/**
 * Represents the current authenticated user's session.
 * <p>
 * Stores the username and associated roles for the active session.
 * Used to manage access control and personalize navigation across the application.
 */
public class Session {

    /** The username of the logged-in user. */
    private String userName = "";

    /** A comma-separated string of roles assigned to the user. */
    private String roles = "";

    /**
     * Constructs a new Session for the given user and roles.
     *
     * @param userName the username of the logged-in user
     * @param roles a comma-separated string of roles (e.g., "Student,Reviewer")
     */
    public Session(String userName, String roles) {
        this.userName = userName;
        this.roles = roles;
    }

    /**
     * Returns the username associated with this session.
     *
     * @return the session user's username
     */
    public String getSessionUserName() {
        return userName;
    }

    /**
     * Returns the roles associated with this session.
     *
     * @return a comma-separated string of roles
     */
    public String getSessionRoles() {
        return roles;
    }
    
    public void setSessionRoles(String role) {
    	this.roles = role;
    }
}
