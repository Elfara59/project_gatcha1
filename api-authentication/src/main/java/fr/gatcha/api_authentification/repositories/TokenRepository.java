package fr.gatcha.api_authentification.repositories;

import fr.gatcha.api_authentification.models.Token;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.Optional;

public interface TokenRepository extends MongoRepository<Token, String> {
    Optional<Token> findByTokenValue(String tokenValue);
}
