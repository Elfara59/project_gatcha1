package fr.gatcha.api_summoners.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.gatcha.api_summoners.dtos.MonsterCreationRequest;
import fr.gatcha.api_summoners.models.BaseMonster;
import fr.gatcha.api_summoners.models.SummonedMonster;
import fr.gatcha.api_summoners.repositories.SummonedMonsterRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map; // Added this import
import java.util.Random;

@Service
public class SummonerService {

    private final SummonedMonsterRepository summonedMonsterRepository;
    private final MonsterAPIService monsterAPIService;
    private final PlayerAPIService playerAPIService;
    private List<BaseMonster> baseMonsters;
    private final Random random = new Random();

    public SummonerService(SummonedMonsterRepository summonedMonsterRepository,
                           MonsterAPIService monsterAPIService,
                           PlayerAPIService playerAPIService) {
        this.summonedMonsterRepository = summonedMonsterRepository;
        this.monsterAPIService = monsterAPIService;
        this.playerAPIService = playerAPIService;
    }

    @PostConstruct
    private void loadBaseMonsters() {
        ObjectMapper mapper = new ObjectMapper();
        try (InputStream is = new ClassPathResource("monsters.json").getInputStream()) {
            baseMonsters = mapper.readValue(is, new TypeReference<List<BaseMonster>>() {});
            System.out.println("Loaded " + baseMonsters.size() + " base monsters.");
        } catch (IOException e) {
            System.err.println("Failed to load base monsters from monsters.json: " + e.getMessage());
            baseMonsters = List.of(); // Initialize as empty list to avoid NullPointerException
        }
    }

    public BaseMonster summonRandomMonster(String ownerUsername) {
        if (baseMonsters == null || baseMonsters.isEmpty()) {
            System.err.println("No base monsters loaded for summoning.");
            return null;
        }

        // Calculate total loot rate for normalization (though typically it sums to 1.0)
        double totalLootRate = baseMonsters.stream().mapToDouble(BaseMonster::getLootRate).sum();
        double randomNumber = random.nextDouble() * totalLootRate;

        BaseMonster summonedBaseMonster = null;
        double cumulativeLootRate = 0.0;
        for (BaseMonster bm : baseMonsters) {
            cumulativeLootRate += bm.getLootRate();
            if (randomNumber <= cumulativeLootRate) {
                summonedBaseMonster = bm;
                break;
            }
        }

        if (summonedBaseMonster == null) {
            // Fallback in case floating point precision issues or totalLootRate < 1
            summonedBaseMonster = baseMonsters.get(random.nextInt(baseMonsters.size()));
        }

        // Buffer the invocation
        SummonedMonster summonedMonster = new SummonedMonster();
        summonedMonster.setOwnerUsername(ownerUsername);
        summonedMonster.setBaseMonsterId(summonedBaseMonster.get_id());
        summonedMonster.setElement(summonedBaseMonster.getElement());
        summonedMonster.setHp(summonedBaseMonster.getHp());
        summonedMonster.setAtk(summonedBaseMonster.getAtk());
        summonedMonster.setDef(summonedBaseMonster.getDef());
        summonedMonster.setVit(summonedBaseMonster.getVit());
        summonedMonster.setSummonDate(LocalDateTime.now());
        summonedMonster.setStatus("PENDING"); // Initial status
        summonedMonsterRepository.save(summonedMonster); // Save to buffer

        // Convert BaseMonster to MonsterCreationRequest for api-monster
        MonsterCreationRequest monsterCreationRequest = new MonsterCreationRequest(
                summonedBaseMonster.get_id(),
                ownerUsername,
                summonedBaseMonster.getElement(),
                summonedBaseMonster.getHp(),
                summonedBaseMonster.getAtk(),
                summonedBaseMonster.getDef(),
                summonedBaseMonster.getVit(),
                1, // Start at level 1
                0.0, // Start with 0 XP
                summonedBaseMonster.getSkills().stream().map(s -> new fr.gatcha.api_summoners.models.Skill(s.getNum(), s.getDmg(), s.getRatio(), s.getCooldown(), s.getLvlMax())).toList()
        );

        String monsterApiResponseBody = monsterAPIService.createMonster(monsterCreationRequest);

        if (monsterApiResponseBody != null) {
            // Assuming response body from api-monster is a JSON string of the created monster
            // Parse the monsterApiResponseBody to get the actual monster ID
            try {
                ObjectMapper responseMapper = new ObjectMapper();
                Map<String, Object> monsterResponseMap = responseMapper.readValue(monsterApiResponseBody, new TypeReference<Map<String, Object>>() {});
                String monsterApiId = (String) monsterResponseMap.get("id"); // Extract ID

                // Update buffer status and monsterApiId
                summonedMonster.setMonsterApiId(monsterApiId);
                summonedMonster.setStatus("MONSTER_API_CREATED");
                summonedMonsterRepository.save(summonedMonster);

                // Add monster to player's list in api-player
                boolean playerUpdated = playerAPIService.addMonsterToPlayer(ownerUsername, monsterApiId);

                if (playerUpdated) {
                    summonedMonster.setStatus("COMPLETED");
                    summonedMonsterRepository.save(summonedMonster);
                    return summonedBaseMonster;
                } else {
                    summonedMonster.setStatus("FAILED_PLAYER_UPDATE");
                    summonedMonsterRepository.save(summonedMonster);
                    return null; // Return null to indicate failure (e.g. inventory full)
                }

            } catch (IOException e) {
                System.err.println("Failed to parse monster creation response from API-Monster: " + e.getMessage());
                summonedMonster.setStatus("FAILED_MONSTER_API_RESPONSE_PARSE");
                summonedMonsterRepository.save(summonedMonster);
            }
        } else {
            summonedMonster.setStatus("FAILED_MONSTER_API_CALL");
            summonedMonsterRepository.save(summonedMonster);
        }

        return null; // Return null if any step failed
    }
}
