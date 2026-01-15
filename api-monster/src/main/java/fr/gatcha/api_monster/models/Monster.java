package fr.gatcha.api_monster.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "monsters")
public class Monster {
    @Id
    private String id; // Unique instance ID
    
    private Integer baseMonsterId; // Reference to the ID in the JSON file
    private String ownerUsername;
    private String name; // Custom name given by player
    
    // Stats
    private String element;
    private int hp;
    private int atk;
    private int def;
    private int vit;
    
    // Progression
    private int level;
    private double currentXp;
    
    private List<Skill> skills;
}
