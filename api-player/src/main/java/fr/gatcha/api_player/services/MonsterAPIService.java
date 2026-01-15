package fr.gatcha.api_player.services;

import fr.gatcha.api_player.dtos.MonsterDetailsResponse;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MonsterAPIService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String MONSTER_API_BASE_URL = "http://api-monster:8080/monsters";

    public Optional<MonsterDetailsResponse> getMonsterById(String monsterId, String authToken) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", authToken);
            headers.setAccept(List.of(MediaType.APPLICATION_JSON));
            HttpEntity<String> entity = new HttpEntity<>(headers);

            // Assuming api-monster has an endpoint GET /monsters/{id}
            String url = MONSTER_API_BASE_URL + "/" + monsterId;
            ResponseEntity<MonsterDetailsResponse> response = restTemplate.exchange(
                    url, HttpMethod.GET, entity, MonsterDetailsResponse.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return Optional.of(response.getBody());
            }
        } catch (Exception e) {
            System.err.println("Error fetching monster " + monsterId + " from Monster API: " + e.getMessage());
        }
        return Optional.empty();
    }

    public List<MonsterDetailsResponse> getMonstersByIds(List<String> monsterIds, String authToken) {
        // This method will call getMonsterById for each ID. 
        // In a real-world scenario, api-monster would ideally have a bulk fetch endpoint.
        return monsterIds.stream()
                         .map(id -> getMonsterById(id, authToken))
                         .filter(Optional::isPresent)
                         .map(Optional::get)
                         .collect(Collectors.toList());
    }
}
