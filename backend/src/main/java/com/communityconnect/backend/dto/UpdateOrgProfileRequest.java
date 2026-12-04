package com.communityconnect.backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateOrgProfileRequest {
    //validation rules:
    @NotBlank(message = "Organization name is required.")
    @Size(max = 100, message = "Organization name cannot exceed 100 characters.")
    private String name;

    @Size(max = 5000, message = "Description cannot exceed 5000 characters.")
    private String description;

    @NotBlank(message = "Organization email is required.")
    @Email(message = "Please provide a valid email address.")
    @Size(max = 255, message = "Email cannot exceed 255 characters.")
    private String email;

    @Size(max = 30, message = "Phone cannot exceed 30 characters.")
    private String phone;

    @Size(max = 500, message = "Logo URL cannot exceed 500 characters.")
    private String logoUrl;

    @Size(max = 500, message = "Website URL cannot exceed 500 characters.")
    private String websiteUrl;

    @Size(max = 255, message = "Address line 1 cannot exceed 255 characters.")
    private String addressLine1;

    @Size(max = 255, message = "Address line 2 cannot exceed 255 characters.")
    private String addressLine2;

    @Size(max = 100, message = "City cannot exceed 100 characters.")
    private String city;

    @Size(max = 100, message = "State cannot exceed 100 characters.")
    private String state;

    @Size(max = 20, message = "Postal code cannot exceed 20 characters.")
    private String postalCode;

    @Size(max = 100, message = "Country cannot exceed 100 characters.")
    private String country;

    public UpdateOrgProfileRequest() {
    }

    public UpdateOrgProfileRequest(String name, String description, String email,
                                   String phone, String logoUrl, String websiteUrl,
                                   String addressLine1, String addressLine2, String city,
                                   String state, String postalCode, String country) {
        this.name = name;
        this.description = description;
        this.email = email;
        this.phone = phone;
        this.logoUrl = logoUrl;
        this.websiteUrl = websiteUrl;
        this.addressLine1 = addressLine1;
        this.addressLine2 = addressLine2;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.country = country;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLogoUrl() {
        return logoUrl;
    }

    public void setLogoUrl(String logoUrl) {
        this.logoUrl = logoUrl;
    }

    public String getWebsiteUrl() {
        return websiteUrl;
    }

    public void setWebsiteUrl(String websiteUrl) {
        this.websiteUrl = websiteUrl;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public String getAddressLine2() {
        return addressLine2;
    }

    public void setAddressLine2(String addressLine2) {
        this.addressLine2 = addressLine2;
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

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }
}