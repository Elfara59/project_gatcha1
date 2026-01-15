package fr.gatcha.api_combat.services;

import fr.gatcha.api_combat.models.Monster;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.Optional;

@Service
public class MonsterAPIService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String MONSTER_API_URL = "http://api-monster:8080/monsters";

    public Optional<Monster> getMonsterById(String id, String token) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", token);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
            
            HttpEntity<String> entity = new HttpEntity<>(headers);
            
            // Assuming api-monster has GET /monsters/{id}
            String url = MONSTER_API_URL + "/" + id;
            ResponseEntity<Monster> response = restTemplate.exchange(url, HttpMethod.GET, entity, Monster.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return Optional.of(response.getBody());
            }
        } catch (Exception e) {
            System.err.println("Error fetching monster " + id + ": " + e.getMessage());
        }
        return Optional.empty();
    }

    public void addExperience(String id, double amount, String token) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", token);
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            String body = "{\"amount\": " + amount + "}";
            HttpEntity<String> entity = new HttpEntity<>(body, headers);
            
            String url = MONSTER_API_URL + "/" + id + "/xp";
            restTemplate.postForEntity(url, entity, String.class);
        } catch (Exception e) {
            System.err.println("Error adding XP to monster " + id + ": " + e.getMessage());
        }
    }
}
