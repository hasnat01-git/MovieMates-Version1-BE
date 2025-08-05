package com.hasnat.moviemates.moviemates.controller;

import com.hasnat.moviemates.moviemates.model.Room;
import com.hasnat.moviemates.moviemates.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {
    private final RoomService roomService;

    @PostMapping("/create")
    public ResponseEntity<Room> createRoom(@RequestBody Room room) {
        room.setId(null); // Let Mongo generate ID
        if (room.getParticipantIds() == null) {
            room.setParticipantIds(new ArrayList<>());
        }
        room.getParticipantIds().add(room.getHostName());
        return ResponseEntity.ok(roomService.createRoom(room));
    }

    @GetMapping("/public")
    public ResponseEntity<List<Room>> getPublicRooms() {
        return ResponseEntity.ok(roomService.getPublicRooms());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Room> getRoomById(@PathVariable String id) {
        return roomService.getRoomById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Room>> searchRoomsByName(@RequestParam String name) {
        List<Room> rooms = roomService.searchRoomsByName(name);
        return ResponseEntity.ok(rooms);
    }


    @GetMapping("")
    public ResponseEntity<List<Room>> getAllRooms() {
        return ResponseEntity.ok(roomService.getAllRooms());
    }

    @PostMapping("/{id}/join")
    public ResponseEntity<?> joinRoom(@PathVariable String id,
                                      @RequestParam String userId,
                                      @RequestParam(required = false) String password) {
        try {
            Optional<Room> optionalRoom = roomService.getRoomById(id);
            if (optionalRoom.isEmpty()) {
                return ResponseEntity.status(404).body("Room not found.");
            }

            Room room = optionalRoom.get();
            if (!roomService.checkPassword(room, password)) {
                return ResponseEntity.status(403).body("Incorrect password.");
            }

            roomService.joinRoom(id, userId);
            return ResponseEntity.ok("Joined successfully.");
        } catch (Exception e) {
            // Log the error and return a 500 error with the exception details
            e.printStackTrace();  // You could replace this with proper logging
            return ResponseEntity.status(500).body("Internal Server Error: " + e.getMessage());
        }
    }


}
