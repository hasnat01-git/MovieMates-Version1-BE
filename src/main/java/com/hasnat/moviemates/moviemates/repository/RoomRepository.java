package com.hasnat.moviemates.moviemates.repository;

import com.hasnat.moviemates.moviemates.model.Room;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends MongoRepository<Room, String> {
    Optional<Room> findById(String id);
    List<Room> findAll();
    List<Room> findByIsPrivateFalse(); // for public rooms
    List<Room> findByNameContainingIgnoreCase(String name);
}
