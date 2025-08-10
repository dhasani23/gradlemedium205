package com.gradlemedium205.usermanagement.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Service class for password management operations including encryption, validation,
 * and enforcement of password policies. This service provides functionality for
 * password strength evaluation, random password generation, and secure password validation.
 * 
 * @author gradlemedium205
 */
@Service
public class PasswordService {

    private final PasswordEncoder passwordEncoder;
    private final int minPasswordLength;
    private final boolean requireSpecialChars;
    
    // Regular expression patterns for password validation
    private static final Pattern SPECIAL_CHARS_PATTERN = Pattern.compile("[^a-zA-Z0-9]");
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("\\d");
    
    // Character sets for random password generation
    private static final String LOWERCASE_CHARS = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGIT_CHARS = "0123456789";
    private static final String SPECIAL_CHARS = "!@#$%^&*()-_=+[]{}|;:,.<>/?";
    
    // Strength ratings
    private static final String STRENGTH_WEAK = "Weak";
    private static final String STRENGTH_MEDIUM = "Medium";
    private static final String STRENGTH_STRONG = "Strong";
    private static final String STRENGTH_VERY_STRONG = "Very Strong";

    /**
     * Constructor with dependency injection for PasswordService
     * 
     * @param passwordEncoder Spring Security password encoder
     */
    public PasswordService(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
        this.minPasswordLength = 8; // Default minimum password length
        this.requireSpecialChars = true; // Default to require special characters
    }

    /**
     * Constructor with all parameters for customized password policies
     * 
     * @param passwordEncoder Spring Security password encoder
     * @param minPasswordLength Minimum required password length
     * @param requireSpecialChars Whether special characters are required
     */
    public PasswordService(PasswordEncoder passwordEncoder, int minPasswordLength, boolean requireSpecialChars) {
        this.passwordEncoder = passwordEncoder;
        this.minPasswordLength = minPasswordLength;
        this.requireSpecialChars = requireSpecialChars;
    }

    /**
     * Encrypts a raw password using secure hashing via Spring Security's PasswordEncoder
     * 
     * @param rawPassword The plain text password to encrypt
     * @return Encrypted password hash
     * @throws IllegalArgumentException if the password is null or empty
     */
    public String encryptPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException("Password cannot be null or empty");
        }
        return passwordEncoder.encode(rawPassword);
    }

    /**
     * Validates a raw password against an encoded password
     * 
     * @param rawPassword The plain text password to validate
     * @param encodedPassword The encoded password to compare against
     * @return true if the password matches, false otherwise
     */
    public boolean validatePassword(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    /**
     * Checks if a password meets policy requirements
     * 
     * @param password The password to validate
     * @return true if the password meets all policy requirements, false otherwise
     */
    public boolean isPasswordValid(String password) {
        if (password == null) {
            return false;
        }
        
        // Check minimum length
        if (password.length() < minPasswordLength) {
            return false;
        }
        
        // Check for at least one uppercase letter
        if (!UPPERCASE_PATTERN.matcher(password).find()) {
            return false;
        }
        
        // Check for at least one lowercase letter
        if (!LOWERCASE_PATTERN.matcher(password).find()) {
            return false;
        }
        
        // Check for at least one digit
        if (!DIGIT_PATTERN.matcher(password).find()) {
            return false;
        }
        
        // Check for special characters if required
        if (requireSpecialChars && !SPECIAL_CHARS_PATTERN.matcher(password).find()) {
            return false;
        }
        
        return true;
    }

    /**
     * Generates a random password of specified length that meets policy requirements
     * 
     * @param length The desired password length (must be at least minPasswordLength)
     * @return A randomly generated password
     * @throws IllegalArgumentException if length is less than minimum required length
     */
    public String generateRandomPassword(int length) {
        if (length < minPasswordLength) {
            throw new IllegalArgumentException(
                    "Password length must be at least " + minPasswordLength + " characters");
        }

        SecureRandom random = new SecureRandom();
        
        // Ensure we have at least one character from each required character class
        StringBuilder password = new StringBuilder();
        password.append(LOWERCASE_CHARS.charAt(random.nextInt(LOWERCASE_CHARS.length())));
        password.append(UPPERCASE_CHARS.charAt(random.nextInt(UPPERCASE_CHARS.length())));
        password.append(DIGIT_CHARS.charAt(random.nextInt(DIGIT_CHARS.length())));
        
        if (requireSpecialChars) {
            password.append(SPECIAL_CHARS.charAt(random.nextInt(SPECIAL_CHARS.length())));
        }
        
        // Generate remaining characters
        String allChars = LOWERCASE_CHARS + UPPERCASE_CHARS + DIGIT_CHARS + 
                (requireSpecialChars ? SPECIAL_CHARS : "");
        
        for (int i = password.length(); i < length; i++) {
            password.append(allChars.charAt(random.nextInt(allChars.length())));
        }
        
        // Shuffle the characters to avoid predictable patterns
        List<Character> charList = password.chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.toList());
        Collections.shuffle(charList, random);
        
        return charList.stream()
                .map(String::valueOf)
                .collect(Collectors.joining());
    }

    /**
     * Evaluates password strength and returns rating
     * 
     * @param password The password to evaluate
     * @return A string rating (Weak, Medium, Strong, Very Strong)
     */
    public String getPasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            return STRENGTH_WEAK;
        }
        
        int score = 0;
        
        // Length score
        if (password.length() >= minPasswordLength) {
            score += 1;
        }
        if (password.length() >= minPasswordLength + 4) {
            score += 1;
        }
        if (password.length() >= minPasswordLength + 8) {
            score += 1;
        }
        
        // Character variety score
        if (LOWERCASE_PATTERN.matcher(password).find()) {
            score += 1;
        }
        if (UPPERCASE_PATTERN.matcher(password).find()) {
            score += 1;
        }
        if (DIGIT_PATTERN.matcher(password).find()) {
            score += 1;
        }
        if (SPECIAL_CHARS_PATTERN.matcher(password).find()) {
            score += 2;
        }
        
        // Special patterns score
        // Check for sequences of 3+ characters (e.g., "abc", "123")
        boolean hasSequence = IntStream.range(0, password.length() - 2)
                .anyMatch(i -> {
                    char c1 = password.charAt(i);
                    char c2 = password.charAt(i + 1);
                    char c3 = password.charAt(i + 2);
                    return (c1 + 1 == c2 && c2 + 1 == c3) || (c1 - 1 == c2 && c2 - 1 == c3);
                });
        
        if (hasSequence) {
            score -= 1;
        }
        
        // Repeated characters penalty
        long repeatedChars = password.chars()
                .mapToObj(c -> (char) c)
                .collect(Collectors.groupingBy(c -> c, Collectors.counting()))
                .values()
                .stream()
                .filter(count -> count > 2)
                .count();
        
        if (repeatedChars > 0) {
            score -= Math.min(2, (int) repeatedChars);
        }
        
        // Determine strength based on score
        if (score <= 2) {
            return STRENGTH_WEAK;
        } else if (score <= 5) {
            return STRENGTH_MEDIUM;
        } else if (score <= 8) {
            return STRENGTH_STRONG;
        } else {
            return STRENGTH_VERY_STRONG;
        }
    }
    
    /**
     * @return the minimum required password length
     */
    public int getMinPasswordLength() {
        return minPasswordLength;
    }

    /**
     * @return whether special characters are required in passwords
     */
    public boolean isRequireSpecialChars() {
        return requireSpecialChars;
    }
    
    // TODO: Add method to suggest password improvements based on strength analysis
    
    // FIXME: The current algorithm for sequence detection only works for alphabetic and numeric sequences
    //        but not for keyboard layout sequences like "qwerty"
}