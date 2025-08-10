package com.gradlemedium205.usermanagement.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Data transfer object for user registration requests.
 * Contains user information and validation rules for new user accounts.
 */
public class UserRegistrationRequest {
    
    // Regular expression for email validation
    private static final String EMAIL_REGEX = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);
    
    // Regular expression for password validation (at least 8 chars, 1 uppercase, 1 lowercase, 1 number)
    private static final String PASSWORD_REGEX = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{8,}$";
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(PASSWORD_REGEX);
    
    // User account fields
    private String username;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private boolean termsAccepted;

    /**
     * Default constructor
     */
    public UserRegistrationRequest() {
    }

    /**
     * Parameterized constructor
     * 
     * @param username     Desired username for the account
     * @param email        Email address for the account
     * @param password     Password for the account
     * @param firstName    User's first name
     * @param lastName     User's last name
     * @param phoneNumber  User's phone number
     * @param dateOfBirth  User's date of birth
     * @param termsAccepted Flag indicating acceptance of terms and conditions
     */
    public UserRegistrationRequest(String username, String email, String password, 
                                  String firstName, String lastName, 
                                  String phoneNumber, LocalDate dateOfBirth, 
                                  boolean termsAccepted) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.termsAccepted = termsAccepted;
    }

    /**
     * Validates the registration request data according to business rules.
     * 
     * @return true if all validations pass, false otherwise
     */
    public boolean isValid() {
        return getValidationErrors().isEmpty();
    }

    /**
     * Returns list of validation error messages based on the registration data.
     * 
     * @return List of validation error messages, empty if no errors
     */
    public List<String> getValidationErrors() {
        List<String> errors = new ArrayList<>();

        // Username validation
        if (username == null || username.trim().isEmpty()) {
            errors.add("Username is required");
        } else if (username.length() < 3 || username.length() > 50) {
            errors.add("Username must be between 3 and 50 characters");
        }

        // Email validation
        if (email == null || email.trim().isEmpty()) {
            errors.add("Email is required");
        } else if (!EMAIL_PATTERN.matcher(email).matches()) {
            errors.add("Email format is invalid");
        }

        // Password validation
        if (password == null || password.trim().isEmpty()) {
            errors.add("Password is required");
        } else if (!PASSWORD_PATTERN.matcher(password).matches()) {
            errors.add("Password must be at least 8 characters and contain uppercase, lowercase, and numeric characters");
        }

        // First name validation
        if (firstName == null || firstName.trim().isEmpty()) {
            errors.add("First name is required");
        }

        // Last name validation
        if (lastName == null || lastName.trim().isEmpty()) {
            errors.add("Last name is required");
        }

        // Date of birth validation
        if (dateOfBirth == null) {
            errors.add("Date of birth is required");
        } else if (dateOfBirth.isAfter(LocalDate.now().minusYears(18))) {
            errors.add("User must be at least 18 years old");
        }

        // Terms and conditions validation
        if (!termsAccepted) {
            errors.add("Terms and conditions must be accepted");
        }

        return errors;
    }

    // Getters and Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public boolean isTermsAccepted() {
        return termsAccepted;
    }

    public void setTermsAccepted(boolean termsAccepted) {
        this.termsAccepted = termsAccepted;
    }

    @Override
    public String toString() {
        // Don't include password in toString for security reasons
        return "UserRegistrationRequest{" +
                "username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", termsAccepted=" + termsAccepted +
                '}';
    }
}