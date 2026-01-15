package fr.gatcha.api_summoners.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "invocations")
public class SummonedMonster {
    @Id
    private String id;
    private String ownerUsername;
    private Integer baseMonsterId;
    private String element;
    private int hp;
    private int atk;
    private int def;
    private int vit;
    // We could store the full list of skills if needed, but for buffering just the base stats might be enough
    // private List<Skill> skills; // uncomment if full skills need to be buffered
    private LocalDateTime summonDate;
    private String status; // e.g., "PENDING", "COMPLETED", "FAILED"
    private String monsterApiId; // The ID returned by the Monster API after successful creation
}
