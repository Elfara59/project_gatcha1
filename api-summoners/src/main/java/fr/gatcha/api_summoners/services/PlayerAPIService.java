package fr.gatcha.api_summoners.services;

import fr.gatcha.api_summoners.dtos.AddMonsterToPlayerRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@Service
public class PlayerAPIService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String PLAYER_API_BASE_URL = "http://api-player:8080/players"; // Assuming an endpoint like /players/{username}/monsters

    public boolean addMonsterToPlayer(String username, String monsterId) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            AddMonsterToPlayerRequest requestBody = new AddMonsterToPlayerRequest(monsterId);
            HttpEntity<AddMonsterToPlayerRequest> request = new HttpEntity<>(requestBody, headers);

            String url = PLAYER_API_BASE_URL + "/" + username + "/monsters";
            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            System.err.println("Error adding monster to player in Player API: " + e.getMessage());
        }
        return false;
    }
}
