package com.communityconnect.backend.dto;

//defines the information the frontend must provide when someone registers
//receives registration information

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequest {
    //validation rules:
    @NotBlank(message = "First name is required.")
    @Size(max = 100, message = "First name cannot exceed 100 characters.")
    private String firstName;

    @NotBlank(message = "Last name is required.")
    @Size(max = 100, message = "Last name cannot exceed 100 characters.")
    private String lastName;

    @NotBlank(message = "Email is required.")
    @Email(message = "Please provide a valid email address.")
    @Size(max = 255, message = "Email cannot exceed 255 characters.")
    private String email;

    @NotBlank(message = "Password is required.")
    //BCrypt has a 72-byte input limit, simple initial safeguard
    //will need to account for byte limit when refining password validation
    @Size(min = 8, max = 72, message = "Password must be between 8 and 72 characters.")
    private String password;

    @Size(max = 30, message = "Phone cannot exceed 30 characters.")
    private String phone;

    //empty constructor allow Spring/Jackson to create these objects when receiving or processing JSON
    //what is Jackson?
    public RegisterRequest(){}

    //parameterized constructors let us create DTOs with all their values at once
    //receives plain-text password, but we'll hash it before saving it to the database (when we connect to UserService)
    public RegisterRequest(String firstName, String lastName, String email, String password, String phone) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.phone = phone;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
