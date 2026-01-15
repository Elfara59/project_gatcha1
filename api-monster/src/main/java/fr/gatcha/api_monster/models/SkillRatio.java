package fr.gatcha.api_monster.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SkillRatio {
    private String stat; // e.g., "atk", "def", "hp"
    private double percent;
}
