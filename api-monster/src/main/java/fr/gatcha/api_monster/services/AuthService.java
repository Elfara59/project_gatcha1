package fr.gatcha.api_monster.services;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {

    private final RestTemplate restTemplate = new RestTemplate();
    // Using the service name defined in docker-compose
    private final String AUTH_API_URL = "http://api-authentication:8080/auth/validate";

    public Optional<String> validateToken(String token) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            // The Auth API expects { "token": "..." }
            Map<String, String> body = Collections.singletonMap("token", token);
            HttpEntity<Map<String, String>> request = new HttpEntity<>(body, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(AUTH_API_URL, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                return Optional.ofNullable((String) response.getBody().get("username"));
            }
        } catch (Exception e) {
            // Log error or handle it
            System.err.println("Error validating token: " + e.getMessage());
        }
        return Optional.empty();
    }
}
