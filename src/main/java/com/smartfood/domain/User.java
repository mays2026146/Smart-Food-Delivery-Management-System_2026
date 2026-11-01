package com.smartfood.domain;

/**
 * Represents a user in the Smart Food Delivery System.
 *
 * <p>A user can have either a CUSTOMER or MANAGER role.</p>
 */
public class User implements java.io.Serializable {

    private final int id;
    private final String username;
    private final String password;
    private final UserRole role;

    /**
     * Creates a new user.
     *
     * @param id unique user identifier
     * @param username user's login username
     * @param password user's password
     * @param role user's system role
     */
    public User(int id, String username, String password, UserRole role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public UserRole getRole() {
        return role;
    }

    /**
     * Checks whether the provided password matches this user's password.
     *
     * @param password password to verify
     * @return true if the password matches; otherwise false
     */
    public boolean checkPassword(String password) {
        return this.password.equals(password);
    }

    @Override
    public String toString() {
        return username + " (" + role + ")";
    }
}
