package com.gradlemedium205.usermanagement.dto;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Data transfer object for user profile update requests.
 * This class holds the data sent by clients when updating user profile information.
 */
public class UserUpdateRequest {
    
    // User's personal information
    private String firstName;
    private String lastName;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    
    // User's address information
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    
    /**
     * Default constructor
     */
    public UserUpdateRequest() {
    }

    /**
     * Fully parameterized constructor
     *
     * @param firstName    User's first name
     * @param lastName     User's last name
     * @param phoneNumber  User's phone number
     * @param dateOfBirth  User's date of birth
     * @param address      User's street address
     * @param city         User's city
     * @param state        User's state/province
     * @param zipCode      User's zip/postal code
     * @param country      User's country
     */
    public UserUpdateRequest(String firstName, String lastName, String phoneNumber, 
            LocalDate dateOfBirth, String address, String city, String state, 
            String zipCode, String country) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.dateOfBirth = dateOfBirth;
        this.address = address;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
        this.country = country;
    }
    
    /**
     * Checks if any fields have been updated (non-null values).
     * 
     * @return true if at least one field has a value, false if all fields are null
     */
    public boolean hasChanges() {
        return firstName != null || lastName != null || phoneNumber != null || 
               dateOfBirth != null || address != null || city != null || 
               state != null || zipCode != null || country != null;
    }
    
    /**
     * Counts how many fields have been updated.
     * 
     * @return The number of non-null fields
     */
    public int countChanges() {
        int count = 0;
        if (firstName != null) count++;
        if (lastName != null) count++;
        if (phoneNumber != null) count++;
        if (dateOfBirth != null) count++;
        if (address != null) count++;
        if (city != null) count++;
        if (state != null) count++;
        if (zipCode != null) count++;
        if (country != null) count++;
        return count;
    }

    // Getters and Setters
    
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

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getZipCode() {
        return zipCode;
    }

    public void setZipCode(String zipCode) {
        this.zipCode = zipCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserUpdateRequest that = (UserUpdateRequest) o;
        return Objects.equals(firstName, that.firstName) &&
               Objects.equals(lastName, that.lastName) &&
               Objects.equals(phoneNumber, that.phoneNumber) &&
               Objects.equals(dateOfBirth, that.dateOfBirth) &&
               Objects.equals(address, that.address) &&
               Objects.equals(city, that.city) &&
               Objects.equals(state, that.state) &&
               Objects.equals(zipCode, that.zipCode) &&
               Objects.equals(country, that.country);
    }

    @Override
    public int hashCode() {
        return Objects.hash(firstName, lastName, phoneNumber, dateOfBirth, 
                           address, city, state, zipCode, country);
    }

    @Override
    public String toString() {
        return "UserUpdateRequest{" +
               "firstName='" + firstName + '\'' +
               ", lastName='" + lastName + '\'' +
               ", phoneNumber='" + phoneNumber + '\'' +
               ", dateOfBirth=" + dateOfBirth +
               ", address='" + address + '\'' +
               ", city='" + city + '\'' +
               ", state='" + state + '\'' +
               ", zipCode='" + zipCode + '\'' +
               ", country='" + country + '\'' +
               '}';
    }
}