package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.SuitableForAttackUnitsFinder;

import java.util.ArrayList;
import java.util.List;

public class SuitableForAttackUnitsFinderImpl implements SuitableForAttackUnitsFinder {
    @Override
    public List<Unit> getSuitableUnits(List<List<Unit>> unitsByRow, boolean isLeftArmyTarget) {
        // Игра передаёт столбцы X. Прикрытие определяется поперёк столбцов.
        Unit[] front = new Unit[21];
        for (List<Unit> column : unitsByRow) {
            for (Unit unit : column) {
                if (unit == null || !unit.isAlive()) {
                    continue;
                }
                int y = unit.getyCoordinate();
                Unit current = front[y];
                if (current == null || (isLeftArmyTarget
                        ? unit.getxCoordinate() > current.getxCoordinate()
                        : unit.getxCoordinate() < current.getxCoordinate())) {
                    front[y] = unit;
                }
            }
        }
        List<Unit> targets = new ArrayList<>();
        for (Unit unit : front) {
            if (unit != null) {
                targets.add(unit);
            }
        }
        return targets;
    }
}
