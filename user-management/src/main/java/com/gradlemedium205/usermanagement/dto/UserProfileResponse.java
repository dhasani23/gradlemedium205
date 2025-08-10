package com.gradlemedium205.usermanagement.dto;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.Objects;

/**
 * Data transfer object for user profile responses containing user and profile information.
 * This class is used to transfer user profile data between the service and presentation layers,
 * encapsulating both basic user information and extended profile details in a single object.
 */
public class UserProfileResponse {
    private Long userId;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private String address;
    private String city;
    private boolean enabled;
    private Set<String> roles;

    /**
     * Default constructor initializing an empty set of roles
     */
    public UserProfileResponse() {
        this.roles = new HashSet<>();
    }

    /**
     * Fully parameterized constructor
     * 
     * @param userId The user's unique identifier
     * @param username The user's username
     * @param email The user's email address
     * @param firstName The user's first name
     * @param lastName The user's last name
     * @param phoneNumber The user's phone number
     * @param dateOfBirth The user's date of birth
     * @param address The user's address
     * @param city The user's city
     * @param enabled Whether the user account is enabled
     * @param roles Set of roles assigned to the user
     */
    public UserProfileResponse(Long userId, String username, String email, String firstName,
                              String lastName, String phoneNumber, LocalDate dateOfBirth,
                              String address, String city, boolean enabled, Set<String> roles) {
        this.userId = userId;
        this.username = username;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.address = address;
        this.city = city;
        this.enabled = enabled;
        this.roles = roles != null ? roles : new HashSet<>();
    }

    /**
     * Returns the user's full name by combining first and last names
     * 
     * @return A string containing the user's full name
     */
    public String getFullName() {
        // FIXME: Handle null cases for first or last name more gracefully
        if (firstName != null && lastName != null) {
            return firstName + " " + lastName;
        } else if (firstName != null) {
            return firstName;
        } else if (lastName != null) {
            return lastName;
        }
        return "";
    }

    // Getters and Setters
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles != null ? roles : new HashSet<>();
    }

    /**
     * Add a single role to the user's set of roles
     * 
     * @param role The role to add
     * @return true if the role was added, false if it was already present
     */
    public boolean addRole(String role) {
        // TODO: Implement validation for role format or allowed values
        if (role != null && !role.trim().isEmpty()) {
            return this.roles.add(role);
        }
        return false;
    }

    /**
     * Remove a role from the user's set of roles
     * 
     * @param role The role to remove
     * @return true if the role was removed, false if it was not present
     */
    public boolean removeRole(String role) {
        return this.roles.remove(role);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserProfileResponse that = (UserProfileResponse) o;
        return enabled == that.enabled &&
                Objects.equals(userId, that.userId) &&
                Objects.equals(username, that.username) &&
                Objects.equals(email, that.email) &&
                Objects.equals(firstName, that.firstName) &&
                Objects.equals(lastName, that.lastName) &&
                Objects.equals(phoneNumber, that.phoneNumber) &&
                Objects.equals(dateOfBirth, that.dateOfBirth) &&
                Objects.equals(address, that.address) &&
                Objects.equals(city, that.city) &&
                Objects.equals(roles, that.roles);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, username, email, firstName, lastName, 
                           phoneNumber, dateOfBirth, address, city, enabled, roles);
    }

    @Override
    public String toString() {
        return "UserProfileResponse{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", address='" + address + '\'' +
                ", city='" + city + '\'' +
                ", enabled=" + enabled +
                ", roles=" + roles +
                '}';
    }
}