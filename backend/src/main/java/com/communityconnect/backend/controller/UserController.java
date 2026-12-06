package com.communityconnect.backend.controller;


import com.communityconnect.backend.dto.*;
import com.communityconnect.backend.entity.User;
import com.communityconnect.backend.security.JwtService;
import com.communityconnect.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

//tells Spring this class handles HTTP requests and returns data (typically JSON)
@RestController
//establishes the base URL for all endpoints in this controller
@RequestMapping("/api/users") //what does this do again?
public class UserController {
    private final UserService userService;
    private final JwtService jwtService;

    //what is this for? -- constructor dependency injection
    //constructor
    public UserController(UserService userService, JwtService jwtService){
        this.userService = userService;
        this.jwtService = jwtService;
    }

//    // Get all active users
//    @GetMapping
//    public List<UserResponse> getAllUsers() {
//        return userService.getAllUsers()
//                .stream()
//                .filter(User::isActive)
//                .map(this::toUserResponse)
//                .toList();
//    }

    //retrieving user
    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable Long id){
        //protect
        if (!getCurrentUserId().equals(id)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only view your own profile."
            );
        }
        User user = userService.getUserById(id);
        return toUserResponse(user);
    }

    //creating/registering user
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    //@Valid tells Spring to check the DTO's validation rules in RegisterRequest before executing method
    public UserResponse registerUser(@Valid @RequestBody RegisterRequest request){
        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setPhone(request.getPhone());

        User savedUser = userService.saveUser(user);

        return toUserResponse(savedUser);
    }

    //logging in user
        //receives email and password, verify credentials through UserService, generate a JWT using user's ID and email
            //return user's info and token
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request){
        User user = userService.login(request.getEmail(), request.getPassword());
        String token = jwtService.generateToken(user.getId(), user.getEmail());
        return new LoginResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                token
        );
    }

    @GetMapping("/me")
    public UserResponse getCurrentUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        User user = userService.getUserById(userId);
        return toUserResponse(user);
    }

    //updating user
    //the controller will receive the DTO, the service will retrieve the existing user,
    // update the permitted fields, and save the changes
    @PutMapping("/{id}")
    public UserResponse updateUserProfile(@PathVariable Long id, @Valid @RequestBody UpdateProfileRequest request){
        //protect
        if (!getCurrentUserId().equals(id)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only update your own profile."
            );
        }
        User updatedUser = userService.updateUserProfile(id, request);
        return toUserResponse(updatedUser);
    }

    //users update their profile
    @PutMapping("/me")
    public UserResponse updateCurrentUser(@Valid @RequestBody UpdateProfileRequest request){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = (Long) authentication.getPrincipal();
        User user = userService.updateUserProfile(userId, request);
        return toUserResponse(user);
    }

    //deactivating user
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateUser(@PathVariable Long id){
        //protect
        if (!getCurrentUserId().equals(id)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You can only deactivate your own account."
            );
        }
        userService.deactivateUser(id);
    }

    private Long getCurrentUserId() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return (Long) authentication.getPrincipal();
    }

    //convert user entity into userResponseDTO
    private UserResponse toUserResponse(User user){
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getProfilePhotoUrl(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.isActive()
        );
    }
}
//When the frontend requests GET /api/users/1:
//1. Spring routes the request to getUserById().
//2. The controller asks UserService to retrieve the user.
//3. The service uses UserRepository to find the database record.
//4. The controller converts the User entity into a UserResponse.
//5. Spring converts that response into JSON and sends it back.
//Notice that we return UserResponse, not User. That means the password field never gets included in the API response.