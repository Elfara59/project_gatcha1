package fr.gatcha.api_monster.services;

import fr.gatcha.api_monster.models.Monster;
import fr.gatcha.api_monster.repositories.MonsterRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MonsterService {

    private final MonsterRepository monsterRepository;

    public MonsterService(MonsterRepository monsterRepository) {
        this.monsterRepository = monsterRepository;
    }

    public Monster createMonster(Monster monster) {
        // Initialize defaults if needed (e.g. level 1, xp 0)
        if (monster.getLevel() == 0) monster.setLevel(1);
        monster.setCurrentXp(0);
        return monsterRepository.save(monster);
    }

    public List<Monster> getMonstersByOwner(String username) {
        return monsterRepository.findByOwnerUsername(username);
    }

    public Optional<Monster> getMonsterById(String id) {
        return monsterRepository.findById(id);
    }

    public Optional<Monster> addExperience(String id, double amount) {
        Optional<Monster> monsterOpt = monsterRepository.findById(id);
        if (monsterOpt.isPresent()) {
            Monster monster = monsterOpt.get();
            double xpNeeded = 50 * Math.pow(1.1, monster.getLevel() - 1);

            monster.setCurrentXp(monster.getCurrentXp() + amount);

            while (monster.getCurrentXp() >= xpNeeded) {
                monster.setCurrentXp(monster.getCurrentXp() - xpNeeded);
                levelUp(monster);
                xpNeeded = 50 * Math.pow(1.1, monster.getLevel() - 1);
            }
            return Optional.of(monsterRepository.save(monster));
        }
        return Optional.empty();
    }

    private void levelUp(Monster monster) {
        monster.setLevel(monster.getLevel() + 1);
        // Increase stats by 10%
        monster.setHp((int)(monster.getHp() * 1.1));
        monster.setAtk((int)(monster.getAtk() * 1.1));
        monster.setDef((int)(monster.getDef() * 1.1));
        monster.setVit((int)(monster.getVit() * 1.1));
    }

    public Optional<Monster> updateMonsterName(String id, String newName) {
        Optional<Monster> monsterOpt = monsterRepository.findById(id);
        if (monsterOpt.isPresent()) {
            Monster monster = monsterOpt.get();
            monster.setName(newName);
            return Optional.of(monsterRepository.save(monster));
        }
        return Optional.empty();
    }
}
