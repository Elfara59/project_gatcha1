package fr.gatcha.api_combat.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Monster {
    private String id;
    private String name; // Added name field
    private String element; // fire, water, wind
    private int hp;
    private int atk;
    private int def;
    private int vit;
    private List<Skill> skills;

    // Internal state for combat
    private int currentHp;
}
