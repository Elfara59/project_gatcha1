package fr.gatcha.api_authentification.services;

import fr.gatcha.api_authentification.models.Token;
import fr.gatcha.api_authentification.models.User;
import fr.gatcha.api_authentification.repositories.TokenRepository;
import fr.gatcha.api_authentification.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;

    public AuthService(UserRepository userRepository, TokenRepository tokenRepository) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
    }

    public Optional<String> login(String username, String password) {
        Optional<User> userOptional = userRepository.findByUsername(username);

        if (userOptional.isPresent() && userOptional.get().getPassword().equals(password)) {
            // Generate a token
            String tokenValue = generateToken(username);
            LocalDateTime expiryDate = LocalDateTime.now().plusHours(1);

            Token token = new Token();
            token.setTokenValue(tokenValue);
            token.setUsername(username);
            token.setExpiryDate(expiryDate);
            tokenRepository.save(token);

            return Optional.of(tokenValue);
        }
        return Optional.empty();
    }

    public Optional<String> validateToken(String tokenValue) {
        Optional<Token> tokenOptional = tokenRepository.findByTokenValue(tokenValue);

        if (tokenOptional.isPresent()) {
            Token token = tokenOptional.get();
            if (token.getExpiryDate().isAfter(LocalDateTime.now())) {
                // Token is valid, update expiry and return username
                token.setExpiryDate(LocalDateTime.now().plusHours(1));
                tokenRepository.save(token);
                return Optional.of(token.getUsername());
            } else {
                // Token expired, delete it
                tokenRepository.delete(token);
            }
        }
        return Optional.empty();
    }

    private String generateToken(String username) {
        // Format: username-date(YYYY/MM/DD)-heure(HH:mm:ss)
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd-HH:mm:ss"));
        return username + "-" + datePart + "-" + UUID.randomUUID().toString(); // Added UUID for uniqueness
    }

    // Helper method to register a user for initial testing
    public User registerUser(User user) {
        if (!userRepository.findByUsername(user.getUsername()).isPresent()) {
            return userRepository.save(user);
        }
        return null; // User already exists
    }
}
