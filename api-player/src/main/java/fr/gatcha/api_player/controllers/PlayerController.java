package fr.gatcha.api_player.controllers;

import fr.gatcha.api_player.dtos.AddExperienceRequest;
import fr.gatcha.api_player.dtos.MonsterDetailsResponse;
import fr.gatcha.api_player.models.Player;
import fr.gatcha.api_player.services.AuthService;
import fr.gatcha.api_player.services.MonsterAPIService;
import fr.gatcha.api_player.services.PlayerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/players")
@CrossOrigin(origins = "*")
public class PlayerController {

    private final PlayerService playerService;
    private final AuthService authService;
    private final MonsterAPIService monsterAPIService; // Inject MonsterAPIService

    public PlayerController(PlayerService playerService, AuthService authService, MonsterAPIService monsterAPIService) {
        this.playerService = playerService;
        this.authService = authService;
        this.monsterAPIService = monsterAPIService;
    }

    // Endpoint to create a player (e.g., when a user first registers via Auth API)
    @PostMapping
    public ResponseEntity<Player> createPlayer(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        if (username == null || username.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        Player player = playerService.createPlayer(username);
        if (player != null) {
            return new ResponseEntity<>(player, HttpStatus.CREATED);
        }
        return new ResponseEntity<>(HttpStatus.CONFLICT); // Player might already exist
    }

    // Endpoint for Summoner API to add a monster to a player's list
    @PostMapping("/{username}/monsters")
    public ResponseEntity<Void> addMonsterToPlayer(
            @PathVariable String username,
            @RequestBody Map<String, String> body) {
        String monsterId = body.get("monsterId");
        if (monsterId == null || monsterId.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
        boolean added = playerService.addMonsterToPlayer(username, monsterId);
        if (added) {
            return new ResponseEntity<>(HttpStatus.OK);
        } else {
            // Player not found or monster already added (or max monster limit reached)
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST); // More specific status could be used
        }
    }

    // Get player details for authenticated user
    @GetMapping("/{username}")
    public ResponseEntity<Player> getPlayerDetails(@RequestHeader("Authorization") String token,
                                                   @PathVariable String username) {
        String cleanToken = token.replace("Bearer ", "");
        Optional<String> authenticatedUsernameOpt = authService.validateToken(cleanToken);

        if (authenticatedUsernameOpt.isPresent() && authenticatedUsernameOpt.get().equals(username)) {
            Optional<Player> player = playerService.getPlayerByUsername(username);
            return player.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } else {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

    // Endpoint to add experience to a player
    @PostMapping("/{username}/xp")
    public ResponseEntity<Player> addExperience(@RequestHeader("Authorization") String token,
                                                @PathVariable String username,
                                                @RequestBody AddExperienceRequest request) {
        String cleanToken = token.replace("Bearer ", "");
        Optional<String> authenticatedUsernameOpt = authService.validateToken(cleanToken);

        if (authenticatedUsernameOpt.isPresent() && authenticatedUsernameOpt.get().equals(username)) {
            Optional<Player> updatedPlayer = playerService.addExperience(username, request.getAmount());
            return updatedPlayer.map(player -> new ResponseEntity<>(player, HttpStatus.OK))
                    .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
        } else {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

    // Endpoint to remove a monster from a player's list
    @DeleteMapping("/{username}/monsters/{monsterId}")
    public ResponseEntity<Void> removeMonster(@RequestHeader("Authorization") String token,
                                              @PathVariable String username,
                                              @PathVariable String monsterId) {
        String cleanToken = token.replace("Bearer ", "");
        Optional<String> authenticatedUsernameOpt = authService.validateToken(cleanToken);

        if (authenticatedUsernameOpt.isPresent() && authenticatedUsernameOpt.get().equals(username)) {
            boolean removed = playerService.removeMonster(username, monsterId);
            if (removed) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT); // 204 No Content
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } else {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

    // Endpoint to get full monster details for a player
    @GetMapping("/{username}/monsters")
    public ResponseEntity<List<MonsterDetailsResponse>> getPlayerMonsters(@RequestHeader("Authorization") String token,
                                                                          @PathVariable String username) {
        String cleanToken = token.replace("Bearer ", "");
        Optional<String> authenticatedUsernameOpt = authService.validateToken(cleanToken);

        if (authenticatedUsernameOpt.isPresent() && authenticatedUsernameOpt.get().equals(username)) {
            Optional<Player> playerOpt = playerService.getPlayerByUsername(username);
            if (playerOpt.isPresent()) {
                List<String> monsterIds = playerOpt.get().getMonsterIds();
                List<MonsterDetailsResponse> monsters = monsterAPIService.getMonstersByIds(monsterIds, token); // Pass original token
                return new ResponseEntity<>(monsters, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } else {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }
}
