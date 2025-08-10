package com.gradlemedium205.usermanagement.service;

import com.gradlemedium205.usermanagement.dto.UserRegistrationRequest;
import com.gradlemedium205.usermanagement.dto.UserUpdateRequest;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service for validating user data and enforcing business rules.
 * This service provides methods to validate user registration data,
 * profile updates, and specific user attributes like email, username, etc.
 */
@Service
public class UserValidationService {

    /**
     * Regex pattern for validating email addresses.
     * Follows standard email format with domain validation.
     */
    private final Pattern emailPattern = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    
    /**
     * Regex pattern for validating phone numbers.
     * Accepts formats like +1-123-456-7890, (123) 456-7890, or 123-456-7890
     */
    private final Pattern phonePattern = Pattern.compile(
            "^(\\+\\d{1,3}( )?)?((\\(\\d{3}\\))|\\d{3})[- .]?\\d{3}[- .]?\\d{4}$");
    
    /**
     * Regex pattern for validating usernames.
     * Allows alphanumeric characters, underscores, and hyphens. 
     * Length between 3-20 characters.
     */
    private final Pattern usernamePattern = Pattern.compile(
            "^[a-zA-Z0-9_-]{3,20}$");
    
    /**
     * Minimum age requirement for user registration in years.
     */
    private static final int MINIMUM_AGE = 13;
    
    /**
     * Maximum allowed length for first and last names.
     */
    private static final int MAX_NAME_LENGTH = 50;

    /**
     * Validates a user registration request and returns a list of error messages.
     * If the list is empty, the request is valid.
     *
     * @param request the user registration request to validate
     * @return list of validation error messages (empty if valid)
     */
    public List<String> validateRegistrationRequest(UserRegistrationRequest request) {
        List<String> errors = new ArrayList<>();
        
        // Check for null request
        if (request == null) {
            errors.add("Registration request cannot be null");
            return errors;
        }
        
        // Validate username
        if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
            errors.add("Username is required");
        } else if (!isValidUsername(request.getUsername())) {
            errors.add("Username must be 3-20 characters and contain only letters, numbers, underscores, or hyphens");
        }
        
        // Validate email
        if (request.getEmail() == null || request.getEmail().trim().isEmpty()) {
            errors.add("Email is required");
        } else if (!isValidEmail(request.getEmail())) {
            errors.add("Email address is not valid");
        }
        
        // Validate password
        if (request.getPassword() == null || request.getPassword().isEmpty()) {
            errors.add("Password is required");
        } else if (request.getPassword().length() < 8) {
            errors.add("Password must be at least 8 characters long");
        }
        // More password validations could be added here (complexity requirements)
        
        // Validate first name
        if (request.getFirstName() == null || request.getFirstName().trim().isEmpty()) {
            errors.add("First name is required");
        } else if (request.getFirstName().length() > MAX_NAME_LENGTH) {
            errors.add("First name cannot exceed " + MAX_NAME_LENGTH + " characters");
        }
        
        // Validate last name
        if (request.getLastName() == null || request.getLastName().trim().isEmpty()) {
            errors.add("Last name is required");
        } else if (request.getLastName().length() > MAX_NAME_LENGTH) {
            errors.add("Last name cannot exceed " + MAX_NAME_LENGTH + " characters");
        }
        
        // Validate phone number (optional field)
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().trim().isEmpty() 
                && !isValidPhoneNumber(request.getPhoneNumber())) {
            errors.add("Phone number format is not valid");
        }
        
        // Validate date of birth
        if (request.getDateOfBirth() != null && !isValidAge(request.getDateOfBirth())) {
            errors.add("You must be at least " + MINIMUM_AGE + " years old to register");
        }
        
        // Validate terms acceptance
        if (!request.isTermsAccepted()) {
            errors.add("You must accept the terms and conditions");
        }
        
        return errors;
    }
    
    /**
     * Validates a user update request and returns a list of error messages.
     * If the list is empty, the request is valid.
     *
     * @param request the user update request to validate
     * @return list of validation error messages (empty if valid)
     */
    public List<String> validateUpdateRequest(UserUpdateRequest request) {
        List<String> errors = new ArrayList<>();
        
        // Check for null request
        if (request == null) {
            errors.add("Update request cannot be null");
            return errors;
        }
        
        // Validate first name if present
        if (request.getFirstName() != null && !request.getFirstName().trim().isEmpty() 
                && request.getFirstName().length() > MAX_NAME_LENGTH) {
            errors.add("First name cannot exceed " + MAX_NAME_LENGTH + " characters");
        }
        
        // Validate last name if present
        if (request.getLastName() != null && !request.getLastName().trim().isEmpty() 
                && request.getLastName().length() > MAX_NAME_LENGTH) {
            errors.add("Last name cannot exceed " + MAX_NAME_LENGTH + " characters");
        }
        
        // Validate phone number if present
        if (request.getPhoneNumber() != null && !request.getPhoneNumber().trim().isEmpty() 
                && !isValidPhoneNumber(request.getPhoneNumber())) {
            errors.add("Phone number format is not valid");
        }
        
        // Validate date of birth if present
        if (request.getDateOfBirth() != null && !isValidAge(request.getDateOfBirth())) {
            errors.add("You must be at least " + MINIMUM_AGE + " years old");
        }
        
        // TODO: Add validation for address fields if needed
        // FIXME: Improve zipcode validation to be country-aware
        
        return errors;
    }
    
    /**
     * Validates if an email address is properly formatted.
     *
     * @param email the email address to validate
     * @return true if the email is valid, false otherwise
     */
    public boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        Matcher matcher = emailPattern.matcher(email);
        return matcher.matches();
    }
    
    /**
     * Validates if a username meets the required format criteria.
     *
     * @param username the username to validate
     * @return true if the username is valid, false otherwise
     */
    public boolean isValidUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        Matcher matcher = usernamePattern.matcher(username);
        return matcher.matches();
    }
    
    /**
     * Validates if a phone number is properly formatted.
     *
     * @param phoneNumber the phone number to validate
     * @return true if the phone number is valid, false otherwise
     */
    public boolean isValidPhoneNumber(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            return false;
        }
        
        Matcher matcher = phonePattern.matcher(phoneNumber);
        return matcher.matches();
    }
    
    /**
     * Validates if a user meets the minimum age requirement based on their date of birth.
     *
     * @param dateOfBirth the date of birth to validate
     * @return true if the user meets the minimum age requirement, false otherwise
     */
    public boolean isValidAge(LocalDate dateOfBirth) {
        if (dateOfBirth == null) {
            return false;
        }
        
        LocalDate today = LocalDate.now();
        Period period = Period.between(dateOfBirth, today);
        return period.getYears() >= MINIMUM_AGE;
    }
}