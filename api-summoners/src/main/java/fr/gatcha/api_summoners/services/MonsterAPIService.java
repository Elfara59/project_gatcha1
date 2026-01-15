package fr.gatcha.api_summoners.services;

import fr.gatcha.api_summoners.dtos.MonsterCreationRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@Service
public class MonsterAPIService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String MONSTER_API_URL = "http://api-monster:8080/monsters";

    public String createMonster(MonsterCreationRequest monsterRequest) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<MonsterCreationRequest> request = new HttpEntity<>(monsterRequest, headers);

            // Expecting a JSON response with the created Monster's ID
            ResponseEntity<String> response = restTemplate.postForEntity(MONSTER_API_URL, request, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // Assuming the response body is the Monster object from api-monster,
                // we'll parse it to get the ID. For now, a simple regex or JSON parsing would be needed.
                // A better approach would be to have a DTO for the Monster response as well.
                // For simplicity, let's just return the full body for now and let the caller parse it.
                // Or, more accurately, we expect a JSON string that we can parse for the ID.
                // As a quick fix, let's assume the body contains the full monster object as JSON.
                // We'll need a more robust parsing here if the ID is nested.
                // For now, let's return the body string, and we'll refine if needed.
                
                // Better approach: Let's assume api-monster returns a JSON object with "id" field.
                // We need to parse the response to extract the ID.
                // For now, I'll return the full string and parse it in SummonerService.
                return response.getBody(); 
            }
        } catch (Exception e) {
            System.err.println("Error creating monster in Monster API: " + e.getMessage());
        }
        return null;
    }
}
