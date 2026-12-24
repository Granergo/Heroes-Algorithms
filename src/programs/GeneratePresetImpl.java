package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GeneratePresetImpl implements GeneratePreset {
    private static final int LIMIT = 11;
    private static final int HEIGHT = 21;
    private static final int CAPACITY = 3 * HEIGHT;

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        List<Unit> types = new ArrayList<>();
        for (Unit type : unitList) {
            if (type.getCost() > 0 && type.getCost() <= maxPoints) {
                types.add(type);
            }
        }
        types.sort(GeneratePresetImpl::compareEfficiency);

        List<Unit> units = new ArrayList<>();
        Map<String, Integer> counts = new HashMap<>();
        int spent = 0;
        for (Unit type : types) {
            if (units.size() == CAPACITY || spent == maxPoints) {
                break;
            }
            String key = type.getUnitType();
            int used = counts.getOrDefault(key, 0);
            int affordable = (maxPoints - spent) / type.getCost();
            int count = Math.min(Math.min(LIMIT - used, affordable), CAPACITY - units.size());
            for (int i = 0; i < count; i++) {
                units.add(recruit(type, used + i + 1, units.size()));
            }
            counts.put(key, used + count);
            spent += count * type.getCost();
        }
        Army army = new Army();
        army.setUnits(units);
        army.setPoints(spent);
        return army;
    }

    // Сравниваем дроби без округления и переполнения int.
    private static int compareEfficiency(Unit a, Unit b) {
        int attack = Long.compare((long) b.getBaseAttack() * a.getCost(),
                                  (long) a.getBaseAttack() * b.getCost());
        if (attack != 0) {
            return attack;
        }
        return Long.compare((long) b.getHealth() * a.getCost(),
                            (long) a.getHealth() * b.getCost());
    }

    private static Unit recruit(Unit type, int number, int slot) {
        return new Unit(type.getUnitType() + " " + number, type.getUnitType(),
                type.getHealth(), type.getBaseAttack(), type.getCost(), type.getAttackType(),
                copy(type.getAttackBonuses()), copy(type.getDefenceBonuses()),
                slot / HEIGHT, slot % HEIGHT);
    }

    private static Map<String, Double> copy(Map<String, Double> bonuses) {
        return bonuses == null ? new HashMap<>() : new HashMap<>(bonuses);
    }
}
