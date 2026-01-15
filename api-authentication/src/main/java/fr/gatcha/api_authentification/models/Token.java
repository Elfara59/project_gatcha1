package fr.gatcha.api_authentification.models;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@Document(collection = "tokens")
public class Token {
    @Id
    private String id;
    private String tokenValue;
    private String username;
    private LocalDateTime expiryDate;
}
