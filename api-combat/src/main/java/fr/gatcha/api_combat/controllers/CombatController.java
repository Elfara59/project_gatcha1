package fr.gatcha.api_combat.controllers;

import fr.gatcha.api_combat.dtos.CombatRequest;
import fr.gatcha.api_combat.models.CombatSession;
import fr.gatcha.api_combat.models.Monster;
import fr.gatcha.api_combat.repositories.CombatRepository;
import fr.gatcha.api_combat.services.CombatService;
import fr.gatcha.api_combat.services.MonsterAPIService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/combat")
@CrossOrigin(origins = "*")
public class CombatController {

    private final CombatService combatService;
    private final MonsterAPIService monsterAPIService;
    private final CombatRepository combatRepository;

    public CombatController(CombatService combatService, MonsterAPIService monsterAPIService, CombatRepository combatRepository) {
        this.combatService = combatService;
        this.monsterAPIService = monsterAPIService;
        this.combatRepository = combatRepository;
    }

    @PostMapping
    public ResponseEntity<CombatSession> startCombat(@RequestHeader("Authorization") String token,
                                                     @RequestBody CombatRequest request) {
        Optional<Monster> m1Opt = monsterAPIService.getMonsterById(request.getMonster1Id(), token);
        Optional<Monster> m2Opt = monsterAPIService.getMonsterById(request.getMonster2Id(), token);

        if (m1Opt.isPresent() && m2Opt.isPresent()) {
            CombatSession session = combatService.simulateCombat(m1Opt.get(), m2Opt.get());
            
            // Reward winner with 25 XP
            if (session.getWinnerId() != null) {
                monsterAPIService.addExperience(session.getWinnerId(), 25.0, token);
            }
            
            return new ResponseEntity<>(session, HttpStatus.OK);
        } else {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST); // Monsters not found
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<CombatSession> getCombatLog(@PathVariable String id) {
        return combatRepository.findById(id)
                .map(session -> new ResponseEntity<>(session, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
}
