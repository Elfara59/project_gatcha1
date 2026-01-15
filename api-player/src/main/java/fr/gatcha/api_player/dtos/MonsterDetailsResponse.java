package fr.gatcha.api_player.dtos;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonsterDetailsResponse {
    private String id;
    private Integer baseMonsterId;
    private String ownerUsername;
    private String name; // Added name field
    private String element;
    private int hp;
    private int atk;
    private int def;
    private int vit;
    private int level;
    private double currentXp;
    private List<Skill> skills;
}
