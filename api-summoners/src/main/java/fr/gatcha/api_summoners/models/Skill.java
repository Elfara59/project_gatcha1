package fr.gatcha.api_summoners.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Skill {
    private int num;
    private int dmg;
    private SkillRatio ratio;
    private int cooldown;
    private int lvlMax;
}
