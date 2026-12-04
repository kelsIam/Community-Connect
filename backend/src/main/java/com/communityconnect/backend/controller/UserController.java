package com.communityconnect.backend.controller;


import com.communityconnect.backend.dto.RegisterRequest;
import com.communityconnect.backend.dto.UpdateProfileRequest;
import com.communityconnect.backend.dto.UserResponse;
import com.communityconnect.backend.entity.User;
import com.communityconnect.backend.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

//tells Spring this class handles HTTP requests and returns data (typically JSON)
@RestController
//establishes the base URL for all endpoints in this controller
@RequestMapping("/api/users") //what does this do again?
public class UserController {
    private final UserService userService;

    //what is this for?
    //constructor
    public UserController(UserService userService){
        this.userService = userService;
    }

    //retrieving user
    @GetMapping("{id}")
    public UserResponse getUserById(@PathVariable Long id){
        User user = userService.getUserById(id);
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getFirstName(),
                user.getEmail(),
                user.getPhone(),
                user.getProfilePhotoUrl(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.isActive()
        );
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

        return new UserResponse(
                savedUser.getId(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                savedUser.getEmail(),
                savedUser.getPhone(),
                savedUser.getProfilePhotoUrl(),
                savedUser.getCreatedAt(),
                savedUser.getUpdatedAt(),
                savedUser.isActive()
        );
    }

    //updating user
    //the controller will receive the DTO, the service will retrieve the existing user,
    // update the permitted fields, and save the changes
    @PutMapping("/{id}")
    public UserResponse updateUserProfile(@PathVariable Long id, @Valid @RequestBody UpdateProfileRequest request){
        User updatedUser = userService.updateUserProfile(id, request);
        return new UserResponse(
                updatedUser.getId(),
                updatedUser.getFirstName(),
                updatedUser.getLastName(),
                updatedUser.getEmail(),
                updatedUser.getPhone(),
                updatedUser.getProfilePhotoUrl(),
                updatedUser.getCreatedAt(),
                updatedUser.getUpdatedAt(),
                updatedUser.isActive()
        );
    }

    //deactivating user
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateUser(@PathVariable Long id){
        userService.deactiveUser(id);
    }
}
//When the frontend requests GET /api/users/1:
//1. Spring routes the request to getUserById().
//2. The controller asks UserService to retrieve the user.
//3. The service uses UserRepository to find the database record.
//4. The controller converts the User entity into a UserResponse.
//5. Spring converts that response into JSON and sends it back.
//Notice that we return UserResponse, not User. That means the password field never gets included in the API response.