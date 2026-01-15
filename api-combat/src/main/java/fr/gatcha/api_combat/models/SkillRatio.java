package fr.gatcha.api_combat.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SkillRatio {
    private String stat;
    private double percent;
}
