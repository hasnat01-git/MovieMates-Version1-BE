package com.hasnat.moviemates.moviemates.service;

import com.hasnat.moviemates.moviemates.model.Room;
import com.hasnat.moviemates.moviemates.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RoomService {
    private final RoomRepository roomRepository;

    public Room createRoom(Room room) {
        return roomRepository.save(room);
    }


    public List<Room> searchRoomsByName(String name) {
        return roomRepository.findByNameContainingIgnoreCase(name);
    }

    public List<Room> getPublicRooms() {
        return roomRepository.findByIsPrivateFalse();
    }

    public boolean checkPassword(Room room, String password) {
        if (!room.isPrivate()) return true;  // If the room is not private, no password is required.

        // Safely check if the password exists
        if (room.getPassword() == null || room.getPassword().trim().isEmpty()) {
            return false;  // If no password is set for the room, return false.
        }

        // If password is set, compare it to the input password
        return room.getPassword().equals(password);
    }


    public Optional<Room> getRoomById(String id) {
        try {
            return roomRepository.findById(id); // Make sure the ID is valid
        } catch (Exception e) {
            e.printStackTrace();  // Log the exception
            return Optional.empty();  // If there's an issue, return an empty Optional
        }
    }





    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public void joinRoom(String roomId, String userId) {
        try {
            Room room = roomRepository.findById(roomId).orElseThrow(() -> new RuntimeException("Room not found"));
            if (!room.getParticipantIds().contains(userId)) {
                room.getParticipantIds().add(userId);
                roomRepository.save(room);  // Save the updated room
            }
        } catch (Exception e) {
            e.printStackTrace();  // Log the exception
            throw new RuntimeException("Error joining room: " + e.getMessage());
        }
    }


}
