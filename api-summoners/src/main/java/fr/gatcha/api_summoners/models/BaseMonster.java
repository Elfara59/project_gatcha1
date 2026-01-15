package fr.gatcha.api_summoners.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaseMonster {
    private Integer _id; // Corresponds to "_id" in the JSON
    private String element;
    private int hp;
    private int atk;
    private int def;
    private int vit;
    private List<Skill> skills;
    private double lootRate; // Probability of invocation
}
