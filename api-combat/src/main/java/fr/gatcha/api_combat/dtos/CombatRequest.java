package fr.gatcha.api_combat.dtos;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CombatRequest {
    private String monster1Id;
    private String monster2Id;
}
