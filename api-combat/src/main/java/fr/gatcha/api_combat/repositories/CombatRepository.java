package fr.gatcha.api_combat.repositories;

import fr.gatcha.api_combat.models.CombatSession;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CombatRepository extends MongoRepository<CombatSession, String> {
}
