package fr.gatcha.api_authentification.controllers;

import fr.gatcha.api_authentification.dtos.LoginRequest;
import fr.gatcha.api_authentification.dtos.TokenResponse;
import fr.gatcha.api_authentification.models.User;
import fr.gatcha.api_authentification.services.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<User> registerUser(@RequestBody User user) {
        User registeredUser = authService.registerUser(user);
        if (registeredUser != null) {
            return new ResponseEntity<>(registeredUser, HttpStatus.CREATED);
        }
        return new ResponseEntity<>(HttpStatus.CONFLICT); // User already exists
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest loginRequest) {
        Optional<String> token = authService.login(loginRequest.getUsername(), loginRequest.getPassword());
        return token.map(s -> new ResponseEntity<>(new TokenResponse(s), HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.UNAUTHORIZED));
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String, String>> validateToken(@RequestBody TokenResponse tokenResponse) {
        Optional<String> username = authService.validateToken(tokenResponse.getToken());
        if (username.isPresent()) {
            return new ResponseEntity<>(Collections.singletonMap("username", username.get()), HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
}
