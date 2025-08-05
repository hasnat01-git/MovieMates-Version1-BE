package com.hasnat.moviemates.moviemates.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "rooms")
public class Room {
    @Id
    private String id;
    private String name;
    private String hostName;

    @JsonProperty("isPrivate")
    private boolean isPrivate;

    private String password;
    private List<String> participantIds = new ArrayList<>();

    private boolean active = true; // Room is inactive if all users leave

    private String screenSharerId; // Only one user can share screen at a time



    private Instant lastLeftTimestamp;
}
