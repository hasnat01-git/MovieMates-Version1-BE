package com.hasnat.moviemates.moviemates.repository;

import com.hasnat.moviemates.moviemates.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    // This method is automatically created by Spring Data JPA
    List<User> findByUsernameContainingIgnoreCase(String username);
}
