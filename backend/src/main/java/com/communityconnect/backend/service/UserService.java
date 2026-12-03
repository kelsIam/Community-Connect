package com.communityconnect.backend.service;

//handles basic user retrieval and saving
//will expand later to include secure registration and profile updates

import com.communityconnect.backend.entity.User;
import com.communityconnect.backend.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository){
        this.userRepository = userRepository;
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
        return userRepository.save(user);
    }
}
