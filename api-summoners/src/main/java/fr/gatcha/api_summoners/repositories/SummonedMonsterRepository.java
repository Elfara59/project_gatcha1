package fr.gatcha.api_summoners.repositories;

import fr.gatcha.api_summoners.models.SummonedMonster;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SummonedMonsterRepository extends MongoRepository<SummonedMonster, String> {
}
