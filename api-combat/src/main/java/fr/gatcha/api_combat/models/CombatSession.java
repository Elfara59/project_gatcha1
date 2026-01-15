package fr.gatcha.api_combat.models;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "combats")
public class CombatSession {
    @Id
    private String id;
    private LocalDateTime date;
    private String winnerId;
    private List<String> logs;
}
