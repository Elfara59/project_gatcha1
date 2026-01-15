package fr.gatcha.api_summoners.dtos;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddMonsterToPlayerRequest {
    private String monsterId;
}
