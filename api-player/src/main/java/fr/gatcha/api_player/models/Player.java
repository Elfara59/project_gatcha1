package fr.gatcha.api_player.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "players")
public class Player {
    @Id
    private String id;
    private String username;
    private int level; // starts at 0 or 1
    private double experience;
    private List<String> monsterIds; // List of monster IDs owned by this player

    // Constructor to initialize basic player with default values
    public Player(String username) {
        this.username = username;
        this.level = 1;
        this.experience = 0.0;
        this.monsterIds = new ArrayList<>();
    }
}
