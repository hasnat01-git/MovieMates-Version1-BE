package com.hasnat.moviemates.moviemates.service;

import com.hasnat.moviemates.moviemates.model.User;
import com.hasnat.moviemates.moviemates.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    // Check if the username is already taken
    public boolean isUsernameTaken(String username) {
        return userRepository.findByUsername(username).isPresent();
    }

    // Register a new user
    public User registerUser(User user) {
        return userRepository.save(user);
    }

    public Optional<User> authenticateByEmailOrUsername(String identifier, String password) {
        Optional<User> userOpt = userRepository.findByEmail(identifier);

        if (userOpt.isEmpty()) {
            userOpt = userRepository.findByUsername(identifier);
        }

        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (user.getPassword().equals(password)) {
                return Optional.of(user);
            }
        }

        return Optional.empty();
    }


    // Authenticate user by email and password
    public Optional<User> authenticateUser(String email, String password) {
        Optional<User> user = userRepository.findByEmail(email);

        if (user.isPresent() && user.get().getPassword().equals(password)) {
            return user;
        }

        return Optional.empty(); // Return empty if credentials don't match
    }

    // Fetch user by ID
    public Optional<User> getUserById(String userId) {
        return userRepository.findById(userId);
    }

    // Send a friend request from one user to another
    public void sendFriendRequest(User user, User mate) {
        // Ensure the request isn't sent to the same user
        if (!user.getId().equals(mate.getId()) && !user.getSentRequests().contains(mate.getId())) {
            user.getSentRequests().add(mate.getId());
            mate.getReceivedRequests().add(user.getId());

            userRepository.save(user);
            userRepository.save(mate);
        }
    }

    // Accept a friend request and confirm the friendship
    public void acceptFriendRequest(User user, User mate) {
        if (user.getReceivedRequests().contains(mate.getId())) {
            user.getReceivedRequests().remove(mate.getId());
            mate.getReceivedRequests().remove(user.getId());

            user.getFriends().add(mate.getId());
            mate.getFriends().add(user.getId());

            userRepository.save(user);
            userRepository.save(mate);
        }
    }

    // Get the list of friend names by user ID
    public List<String> getFriendsNames(String userId) {
        // Fetch the user from the database
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Map friend IDs to friend usernames
        return user.getFriends().stream()
                .map(friendId -> {
                    User friend = userRepository.findById(friendId)
                            .orElseThrow(() -> new RuntimeException("Friend not found"));
                    return friend.getUsername(); // Get the username instead of the ID
                })
                .collect(Collectors.toList());
    }

    // Reject a friend request
    public void rejectFriendRequest(User user, User mate) {
        if (user.getReceivedRequests().contains(mate.getId())) {
            user.getReceivedRequests().remove(mate.getId());
            mate.getSentRequests().remove(user.getId());

            userRepository.save(user);
            userRepository.save(mate);
        }
    }

    // Fetch a user's friends, optionally with names
    public List<String> getFriends(String userId, boolean showNames) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // If showNames is true, return the friend names; otherwise, return the friend IDs
        if (showNames) {
            return getFriendsNames(userId);
        } else {
            return user.getFriends();
        }
    }

    public List<User> findUsersByIds(List<String> ids) {
        return userRepository.findAllById(ids);
    }
    public List<User> searchUsers(String query) {
        // This assumes your UserRepository has a method to search by username
        return userRepository.findByUsernameContainingIgnoreCase(query);
    }
}
