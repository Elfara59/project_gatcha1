package fr.gatcha.api_summoners.controllers;

import fr.gatcha.api_summoners.models.BaseMonster;
import fr.gatcha.api_summoners.services.AuthService;
import fr.gatcha.api_summoners.services.SummonerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/summon")
@CrossOrigin(origins = "*")
public class SummonerController {

    private final SummonerService summonerService;
    private final AuthService authService;

    public SummonerController(SummonerService summonerService, AuthService authService) {
        this.summonerService = summonerService;
        this.authService = authService;
    }

    @PostMapping
    public ResponseEntity<BaseMonster> summonMonster(@RequestHeader("Authorization") String token) {
        String cleanToken = token.replace("Bearer ", "");
        Optional<String> usernameOpt = authService.validateToken(cleanToken);

        if (usernameOpt.isPresent()) {
            BaseMonster summonedMonster = summonerService.summonRandomMonster(usernameOpt.get());
            if (summonedMonster != null) {
                return new ResponseEntity<>(summonedMonster, HttpStatus.OK);
            } else {
                // Assuming null means business logic failure (like full inventory)
                return new ResponseEntity<>(HttpStatus.FORBIDDEN);
            }
        } else {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
    }
}
