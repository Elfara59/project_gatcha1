package fr.gatcha.api_combat.services;

import fr.gatcha.api_combat.models.CombatSession;
import fr.gatcha.api_combat.models.Monster;
import fr.gatcha.api_combat.models.Skill;
import fr.gatcha.api_combat.repositories.CombatRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class CombatService {

    private final CombatRepository combatRepository;

    public CombatService(CombatRepository combatRepository) {
        this.combatRepository = combatRepository;
    }

    public CombatSession simulateCombat(Monster m1, Monster m2) {
        // Initialize state
        m1.setCurrentHp(m1.getHp());
        m2.setCurrentHp(m2.getHp());
        
        // Ensure names are set (fallback to Element if null)
        if (m1.getName() == null) m1.setName(m1.getElement() + " Monster");
        if (m2.getName() == null) m2.setName(m2.getElement() + " Monster");
        
        m1.getSkills().forEach(s -> s.setCurrentCooldown(0));
        m2.getSkills().forEach(s -> s.setCurrentCooldown(0));
        
        // Sort skills by num descending for priority logic
        m1.getSkills().sort(Comparator.comparingInt(Skill::getNum).reversed());
        m2.getSkills().sort(Comparator.comparingInt(Skill::getNum).reversed());

        List<String> logs = new ArrayList<>();
        int turn = 1;
        
        // Determine turn order based on VIT (Speed)
        Monster first = m1.getVit() >= m2.getVit() ? m1 : m2;
        Monster second = first == m1 ? m2 : m1;

        while (m1.getCurrentHp() > 0 && m2.getCurrentHp() > 0) {
            logs.add("--- Turn " + turn + " ---");
            
            // First attacks Second
            if (!attack(first, second, logs)) break;
            
            // Second attacks First
            if (!attack(second, first, logs)) break;

            turn++;
            if (turn > 100) { // Safety break
                logs.add("Combat timed out (100 turns). Draw.");
                break;
            }
        }

        CombatSession session = new CombatSession();
        session.setDate(LocalDateTime.now());
        session.setLogs(logs);
        session.setWinnerId(m1.getCurrentHp() > 0 ? m1.getId() : m2.getId());
        
        return combatRepository.save(session);
    }

    private boolean attack(Monster attacker, Monster defender, List<String> logs) {
        // Find available skill
        Skill skillToUse = attacker.getSkills().stream()
                .filter(s -> s.getCurrentCooldown() == 0)
                .findFirst()
                .orElse(null);

        if (skillToUse == null) {
            // Should not happen if there is a skill with 0 cooldown (basic attack?)
            // Assuming skill 1 usually has 0 cooldown or low cooldown. 
            // If all on CD, struggle? PDF implies "tant que le cooldown est à 0".
            // If no skill available, skip turn?
            logs.add(attacker.getName() + " has no skills ready!");
            reduceCooldowns(attacker, null); // Still reduce CDs
            return true;
        }

        // Calculate damage
        double bonusDamage = 0;
        if (skillToUse.getRatio() != null) {
            String stat = skillToUse.getRatio().getStat();
            double percent = skillToUse.getRatio().getPercent();
            double statValue = 0;
            switch (stat.toLowerCase()) {
                case "atk": statValue = attacker.getAtk(); break;
                case "def": statValue = attacker.getDef(); break;
                case "hp": statValue = attacker.getHp(); break; // Max HP
                case "vit": statValue = attacker.getVit(); break;
            }
            bonusDamage = statValue * (percent / 100.0);
        }
        
        int totalDamage = (int) (skillToUse.getDmg() + bonusDamage);
        
        // Apply defense reduction? PDF doesn't specify damage formula involving DEF of defender.
        // Usually Dmg - Def. I'll implement simple reduction: Damage * (100 / (100 + Def)) standard RPG formula
        // Or just raw damage if "make it simple". The PDF example just shows skills being used.
        // I will do: Damage = TotalDamage - (DefenderDef * 0.5). Minimum 1.
        int actualDamage = Math.max(1, totalDamage - (int)(defender.getDef() * 0.5));

        defender.setCurrentHp(defender.getCurrentHp() - actualDamage);
        
        logs.add(attacker.getName() + " uses Skill " + skillToUse.getNum() + " (CD: " + skillToUse.getCooldown() + ")");
        logs.add("Deals " + actualDamage + " damage to " + defender.getName() + ". Remaining HP: " + defender.getCurrentHp());

        // Set Cooldown
        skillToUse.setCurrentCooldown(skillToUse.getCooldown() + 1); // +1 because it decrements end of turn? 
        // Logic says "skill 3 (4 turns)". Meaning next 4 turns it's unavailable.
        // My logic decrements immediately after use? No, usually decrements at start of next turn.
        // I will decrement ALL skills of attacker by 1 (except the one just used).
        
        reduceCooldowns(attacker, skillToUse);
        
        return defender.getCurrentHp() > 0;
    }

    private void reduceCooldowns(Monster monster, Skill usedSkill) {
        for (Skill s : monster.getSkills()) {
            if (s == usedSkill) {
                // The skill just used needs its cooldown set.
                // If Cooldown is 2, it means it skips 2 turns.
                // In this loop, we just set it.
                 // We already set it in attack().
            } else {
                if (s.getCurrentCooldown() > 0) {
                    s.setCurrentCooldown(s.getCurrentCooldown() - 1);
                }
            }
        }
    }
}
