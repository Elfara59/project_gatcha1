package fr.gatcha.api_player.services;

import fr.gatcha.api_player.models.Player;
import fr.gatcha.api_player.repositories.PlayerRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PlayerService {

    private final PlayerRepository playerRepository;

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public Player createPlayer(String username) {
        if (!playerRepository.findByUsername(username).isPresent()) {
            Player newPlayer = new Player(username);
            return playerRepository.save(newPlayer);
        }
        return playerRepository.findByUsername(username).get(); // Return existing player
    }

    public Optional<Player> getPlayerByUsername(String username) {
        return playerRepository.findByUsername(username);
    }

    public boolean addMonsterToPlayer(String username, String monsterId) {
        Optional<Player> playerOptional = playerRepository.findByUsername(username);
        if (playerOptional.isPresent()) {
            Player player = playerOptional.get();
            // Check if player has space for more monsters
            // Rule: Max monsters = Player Level
            int maxMonsters = player.getLevel();
            if (player.getMonsterIds().size() >= maxMonsters) {
                return false; // Not enough space
            }

            if (!player.getMonsterIds().contains(monsterId)) {
                player.getMonsterIds().add(monsterId);
                playerRepository.save(player);
                return true;
            }
            return false; // Monster already added
        }
        return false; // Player not found
    }

    public Optional<Player> addExperience(String username, double amount) {
        Optional<Player> playerOptional = playerRepository.findByUsername(username);
        if (playerOptional.isPresent()) {
            Player player = playerOptional.get();
            double xpNeeded = calculateXpForLevel(player.getLevel());
            
            player.setExperience(player.getExperience() + amount);
            
            // Check for level up
            while (player.getExperience() >= xpNeeded && player.getLevel() < 50) {
                player.setExperience(player.getExperience() - xpNeeded);
                player.setLevel(player.getLevel() + 1);
                xpNeeded = calculateXpForLevel(player.getLevel());
            }
            // Cap level at 50
            if (player.getLevel() >= 50) {
                player.setExperience(0); // Max level logic can vary, keeping it simple
            }

            return Optional.of(playerRepository.save(player));
        }
        return Optional.empty();
    }

    public boolean removeMonster(String username, String monsterId) {
        Optional<Player> playerOptional = playerRepository.findByUsername(username);
        if (playerOptional.isPresent()) {
            Player player = playerOptional.get();
            boolean removed = player.getMonsterIds().remove(monsterId);
            if (removed) {
                playerRepository.save(player);
                return true;
            }
        }
        return false;
    }

    private double calculateXpForLevel(int level) {
        // "commence à 50 pas d’xp pour level up au niveau 1 pour passer niveau 2 puis est multiplié par 1,1 à chaque niveau"
        // Level 1 -> 50
        // Level 2 -> 50 * 1.1
        // Level 3 -> 50 * 1.1 * 1.1
        return 50 * Math.pow(1.1, level - 1);
    }
}
