package com.hasnat.moviemates.moviemates.controller;

import com.hasnat.moviemates.moviemates.model.User;
import com.hasnat.moviemates.moviemates.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // Register a new user
    @PostMapping("/register")
    public ResponseEntity<User> registerUser(@RequestBody User user) {
        if (userService.isUsernameTaken(user.getUsername())) {
            return ResponseEntity.status(400).body(null); // Username already taken
        }
        User createdUser = userService.registerUser(user);
        return ResponseEntity.ok(createdUser);
    }

    @PostMapping("/login")
    public ResponseEntity<User> loginUser(@RequestBody User user) {
        String identifier = user.getEmail();  // This will hold either email or username
        String password = user.getPassword();

        Optional<User> existingUser = userService.authenticateByEmailOrUsername(identifier, password);

        if (existingUser.isEmpty()) {
            return ResponseEntity.status(401).body(null); // Invalid credentials
        }

        return ResponseEntity.ok(existingUser.get());
    }



    // Fetch user friends by userId as names
    @GetMapping("/{userId}/friends-names")
    public List<String> getFriendsNames(@PathVariable String userId) {
        return userService.getFriendsNames(userId);
    }

    // Fetch user friends by userId as IDs
    @GetMapping("/{userId}/friends")
    public ResponseEntity<List<String>> getFriends(@PathVariable String userId) {
        Optional<User> userOpt = userService.getUserById(userId);

        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(null);
        }

        User user = userOpt.get();
        return ResponseEntity.ok(user.getFriends());
    }

    // Fetch user details by ID
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable String id) {
        Optional<User> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(404).body(null));  // 404 if user not found
    }

    // Send a friend request to another user
    @PostMapping("/{userId}/send-request/{mateId}")
    public ResponseEntity<String> sendFriendRequest(@PathVariable String userId, @PathVariable String mateId) {
        Optional<User> userOpt = userService.getUserById(userId);
        Optional<User> mateOpt = userService.getUserById(mateId);

        if (userOpt.isEmpty() || mateOpt.isEmpty()) {
            return ResponseEntity.status(404).body("User or Mate not found.");
        }

        User user = userOpt.get();
        User mate = mateOpt.get();

        userService.sendFriendRequest(user, mate);
        return ResponseEntity.ok("Friend request sent.");
    }

    // Accept a friend request
    @PostMapping("/{userId}/accept-request/{mateId}")
    public ResponseEntity<User> acceptFriendRequest(@PathVariable String userId, @PathVariable String mateId) {
        Optional<User> userOpt = userService.getUserById(userId);
        Optional<User> mateOpt = userService.getUserById(mateId);

        if (userOpt.isEmpty() || mateOpt.isEmpty()) {
            // Return a 404 with no body for simplicity
            return ResponseEntity.status(404).body(null);
        }

        User user = userOpt.get();
        User mate = mateOpt.get();

        userService.acceptFriendRequest(user, mate);

        // Fetch the updated user object after the service call
        Optional<User> updatedUserOpt = userService.getUserById(userId);

        // Return the updated user object as JSON
        return updatedUserOpt.map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(500).body(null));
    }

    // Reject a friend request
    @PostMapping("/{userId}/reject-request/{mateId}")
    public ResponseEntity<String> rejectFriendRequest(@PathVariable String userId, @PathVariable String mateId) {
        Optional<User> userOpt = userService.getUserById(userId);
        Optional<User> mateOpt = userService.getUserById(mateId);

        if (userOpt.isEmpty() || mateOpt.isEmpty()) {
            return ResponseEntity.status(404).body("User or Mate not found.");
        }

        User user = userOpt.get();
        User mate = mateOpt.get();

        userService.rejectFriendRequest(user, mate);
        return ResponseEntity.ok("Friend request rejected.");
    }

    // Search for a user by their username
    @GetMapping("/search")
    public List<User> searchUsers(@RequestParam String query) {
        return userService.searchUsers(query);
    }

    @PostMapping("/find-by-ids")
    public ResponseEntity<List<User>> findUsersByIds(@RequestBody List<String> ids) {
        if (ids.isEmpty()) {
            return ResponseEntity.ok(List.of());
        }
        List<User> users = userService.findUsersByIds(ids);
        return ResponseEntity.ok(users);
    }

}
