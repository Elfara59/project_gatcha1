package fr.gatcha.api_monster.controllers;

import fr.gatcha.api_monster.models.Monster;
import fr.gatcha.api_monster.services.AuthService;
import fr.gatcha.api_monster.services.MonsterService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/monsters")
@CrossOrigin(origins = "*")
public class MonsterController {

    private final MonsterService monsterService;
    private final AuthService authService;

    public MonsterController(MonsterService monsterService, AuthService authService) {
        this.monsterService = monsterService;
        this.authService = authService;
    }

    @GetMapping
    public ResponseEntity<List<Monster>> getMyMonsters(@RequestHeader("Authorization") String token) {
        // Basic token extraction (handle "Bearer " prefix if present, though PDF implies raw token might be sent)
        String cleanToken = token.replace("Bearer ", "");
        
        Optional<String> usernameOpt = authService.validateToken(cleanToken);
        
        if (usernameOpt.isPresent()) {
            List<Monster> monsters = monsterService.getMonstersByOwner(usernameOpt.get());
            return new ResponseEntity<>(monsters, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

    // Endpoint for Summoner API to create a monster
    // In a real scenario, this should be secured (e.g. mutual TLS, internal network only, or admin token)
    // For now, we will allow it but maybe we should still require a valid user token so we know who owns it?
    // The PDF says: "L'API Invocation envoie l'information du monstre invoqué à l'API Monstres."
    // "L'API Invocation transmet l'id ainsi récupéré à l'API Joueur"
    @PostMapping
    public ResponseEntity<Monster> addMonster(@RequestBody Monster monster) {
        // We assume the monster object comes with ownerUsername populated by the Summoner API
        Monster createdMonster = monsterService.createMonster(monster);
        return new ResponseEntity<>(createdMonster, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Monster> getMonsterById(@RequestHeader("Authorization") String token,
                                                  @PathVariable String id) {
        String cleanToken = token.replace("Bearer ", "");
        Optional<String> usernameOpt = authService.validateToken(cleanToken);

        if (usernameOpt.isPresent()) {
            Optional<Monster> monsterOpt = monsterService.getMonsterById(id);
            if (monsterOpt.isPresent() && monsterOpt.get().getOwnerUsername().equals(usernameOpt.get())) {
                return new ResponseEntity<>(monsterOpt.get(), HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND); // Monster not found or not owned by user
            }
        } else {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }

    @PostMapping("/{id}/xp")
    public ResponseEntity<Monster> addExperience(@RequestHeader("Authorization") String token,
                                                 @PathVariable String id,
                                                 @RequestBody java.util.Map<String, Double> body) {
        String cleanToken = token.replace("Bearer ", "");
        Optional<String> usernameOpt = authService.validateToken(cleanToken);

        if (usernameOpt.isPresent()) {
            Double amount = body.get("amount");
            if (amount == null) return new ResponseEntity<>(HttpStatus.BAD_REQUEST);

            // We implicitly check ownership inside addExperience via getMonsterById logic? 
            // Actually service doesn't check owner. We should check it here.
            Optional<Monster> monsterCheck = monsterService.getMonsterById(id);
            if (monsterCheck.isPresent() && monsterCheck.get().getOwnerUsername().equals(usernameOpt.get())) {
                 Optional<Monster> updated = monsterService.addExperience(id, amount);
                 return updated.map(monster -> new ResponseEntity<>(monster, HttpStatus.OK))
                         .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
            } else {
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            }
        }
        return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Monster> renameMonster(@RequestHeader("Authorization") String token,
                                                 @PathVariable String id,
                                                 @RequestBody java.util.Map<String, String> body) {
        String cleanToken = token.replace("Bearer ", "");
        Optional<String> usernameOpt = authService.validateToken(cleanToken);

        if (usernameOpt.isPresent()) {
            String newName = body.get("name");
            if (newName == null || newName.trim().isEmpty()) return new ResponseEntity<>(HttpStatus.BAD_REQUEST);

            // Verify ownership
            Optional<Monster> monsterCheck = monsterService.getMonsterById(id);
            if (monsterCheck.isPresent() && monsterCheck.get().getOwnerUsername().equals(usernameOpt.get())) {
                 Optional<Monster> updated = monsterService.updateMonsterName(id, newName);
                 return updated.map(monster -> new ResponseEntity<>(monster, HttpStatus.OK))
                         .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
            } else {
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            }
        }
        return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
    }
}
