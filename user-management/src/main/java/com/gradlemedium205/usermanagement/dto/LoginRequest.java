package com.gradlemedium205.usermanagement.dto;

import java.io.Serializable;
import java.util.Objects;

/**
 * Data transfer object for authentication login requests.
 * This class handles the data submitted during user login attempts.
 */
public class LoginRequest implements Serializable {

    private static final long serialVersionUID = 1L;
    
    private String usernameOrEmail;
    private String password;
    private boolean rememberMe;
    
    /**
     * Default constructor
     */
    public LoginRequest() {
        // Default constructor
    }
    
    /**
     * Full constructor with all fields
     * 
     * @param usernameOrEmail Username or email for login
     * @param password Password for authentication
     * @param rememberMe Flag to remember the user session
     */
    public LoginRequest(String usernameOrEmail, String password, boolean rememberMe) {
        this.usernameOrEmail = usernameOrEmail;
        this.password = password;
        this.rememberMe = rememberMe;
    }
    
    /**
     * Validates the login request data
     * - Username/email must not be null or empty
     * - Password must not be null or empty
     * 
     * @return true if the request data is valid, false otherwise
     */
    public boolean isValid() {
        // Check if username/email is provided
        if (usernameOrEmail == null || usernameOrEmail.trim().isEmpty()) {
            return false;
        }
        
        // Check if password is provided
        if (password == null || password.trim().isEmpty()) {
            return false;
        }
        
        // TODO: Add additional validation like minimum length checks for security
        // FIXME: Consider implementing more sophisticated validation rules
        
        return true;
    }
    
    // Getters and Setters
    
    /**
     * @return the usernameOrEmail
     */
    public String getUsernameOrEmail() {
        return usernameOrEmail;
    }
    
    /**
     * @return the username (alias for usernameOrEmail)
     */
    public String getUsername() {
        return usernameOrEmail;
    }
    
    /**
     * @param usernameOrEmail the usernameOrEmail to set
     */
    public void setUsernameOrEmail(String usernameOrEmail) {
        this.usernameOrEmail = usernameOrEmail;
    }
    
    /**
     * @return the password
     */
    public String getPassword() {
        return password;
    }
    
    /**
     * @param password the password to set
     */
    public void setPassword(String password) {
        this.password = password;
    }
    
    /**
     * @return the rememberMe flag
     */
    public boolean isRememberMe() {
        return rememberMe;
    }
    
    /**
     * @param rememberMe the rememberMe flag to set
     */
    public void setRememberMe(boolean rememberMe) {
        this.rememberMe = rememberMe;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        LoginRequest that = (LoginRequest) o;
        
        return rememberMe == that.rememberMe &&
               Objects.equals(usernameOrEmail, that.usernameOrEmail) &&
               Objects.equals(password, that.password);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(usernameOrEmail, password, rememberMe);
    }
    
    @Override
    public String toString() {
        // Intentionally not including password in toString for security reasons
        return "LoginRequest{" +
                "usernameOrEmail='" + usernameOrEmail + '\'' +
                ", rememberMe=" + rememberMe +
                '}';
    }
}