package fr.gatcha.api_summoners.dtos;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

// This DTO mirrors the Monster model expected by the api-monster service
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonsterCreationRequest {
    private Integer baseMonsterId;
    private String ownerUsername;
    private String element;
    private int hp;
    private int atk;
    private int def;
    private int vit;
    private int level;
    private double currentXp;
    private List<fr.gatcha.api_summoners.models.Skill> skills; // Use the Skill model from api-summoners
}
