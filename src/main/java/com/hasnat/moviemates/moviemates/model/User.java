package com.hasnat.moviemates.moviemates.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "users")
public class User {
    @Id
    private String id;

    private String username;
    private String email;

    private String password;


    private List<String> friends = new ArrayList<>();
    private List<String> sentRequests = new ArrayList<>();
    private List<String> receivedRequests = new ArrayList<>();

    private String currentRoomId;

}