package fr.gatcha.api_monster.repositories;

import fr.gatcha.api_monster.models.Monster;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface MonsterRepository extends MongoRepository<Monster, String> {
    List<Monster> findByOwnerUsername(String ownerUsername);
}
