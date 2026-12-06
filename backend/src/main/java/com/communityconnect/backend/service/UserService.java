package com.communityconnect.backend.service;

//handles basic user retrieval and saving
//will expand later to include secure registration and profile updates

import com.communityconnect.backend.dto.UpdateProfileRequest;
import com.communityconnect.backend.entity.User;
import com.communityconnect.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Locale;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder){
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    //login verification logic:
        //backend checks whether email belongs to an existing account, if it's active,
        //and if submitted password matches the stored BCrypt hash
    public User login(String email, String rawPassword){
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        //retrieves the account
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password."));
        //prevents deactivated accounts from logging in
        if(!user.isActive()){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }
        //compares the submitted password against the stored BCrypt hash
        if(!passwordEncoder.matches(rawPassword, user.getPassword())){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }
        return user;
    }

    //Retrieve all users
    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    //Retrieve a user by ID
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found with ID: " + id
                ));
    }

    //Retrieve a user by email
    public User getUserByEmail(String email){
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        return userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new IllegalArgumentException(
                        "User not found with email: " + normalizedEmail
                ));
    }

    //Check whether an email is already registered
    public boolean emailExists(String email){
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        return userRepository.existsByEmail(normalizedEmail);
    }

    //Create/save a user -- why only set email?
    //IMPORTANT: The password must already be securely hashed
    public User saveUser(User user){
        user.setEmail(user.getEmail().trim().toLowerCase(Locale.ROOT));
        //takes the submitted password, hashes it using BCrypt, and replaces the plain-text value before saving user
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    //why do we only create/save/update a user through setEmail?
    //the saveUser method receives an entire User object, not just an email address
    //object contains name, email, password, phone, and photo URL
    //email setter is there to normalize email before saving it
    //then the save() method saves the entire object including all its populated fields

    //retrieve user, normalize email, check whether email exists, update fields, save updated user
    public User updateUserProfile(Long id, UpdateProfileRequest request){
        User user = getUserById(id);
        String normalizedEmail = request.getEmail().trim().toLowerCase(Locale.ROOT);
        //check whether another user already uses this email
        if (!user.getEmail().equals(normalizedEmail)
                && emailExists(normalizedEmail)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already in use."
            );
        }

        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setEmail(normalizedEmail);
        user.setPhone(request.getPhone());
        user.setProfilePhotoUrl(request.getProfilePhotoUrl());

        return userRepository.save(user);
    }

    //deactivating user
    public User deactivateUser(Long id){
        User user = getUserById(id);
        if(!user.isActive()){
            return user;
        }
        user.setActive(false);
        return userRepository.save(user);
    }
}
