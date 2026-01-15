package fr.gatcha.api_monster.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Skill {
    private int num;
    private int dmg; // Base damage
    private SkillRatio ratio;
    private int cooldown;
    private int lvlMax; // Max improvement level
    private int level; // Current improvement level (starts at 0 or 1)
}
