package com.communityconnect.backend.dto;

//receive the user's email and password when they log in

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class LoginRequest {
    //accepts an email and password from the frontend
    //validates that neither field is blank
    //checks that the email has a valid format
    //does not story or modify credentials itself. That's the service's responsibility.
    @NotBlank(message = "Email is required.")
    //pattern explicitly permits whitespace at the beginning and end while rejecting malformed emails
    @Pattern(
            regexp = "^\\s*[^\\s@]+@[^\\s@]+\\.[^\\s@]+\\s*$",
            message = "Please provide a valid email address."
    )
    private String email;

    @NotBlank(message = "Password is required.")
    private String password;

    public LoginRequest() {}

    public LoginRequest(String email, String password) {
        this.email = email;
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email == null ? null : email.trim();
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
