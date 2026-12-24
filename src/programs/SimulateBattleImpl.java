package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SimulateBattleImpl implements SimulateBattle {
    // GameScreen устанавливает поле по имени через reflection.
    private PrintBattleLog printBattleLog = (actor, target) -> {};

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        List<Unit> players = new ArrayList<>(playerArmy.getUnits());
        List<Unit> computers = new ArrayList<>(computerArmy.getUnits());
        while (true) {
            prepare(players);
            prepare(computers);
            if (players.isEmpty() || computers.isEmpty()) {
                return;
            }
            int[] alive = {players.size(), computers.size()};
            int[] next = new int[2];
            int side = players.get(0).getBaseAttack() >= computers.get(0).getBaseAttack() ? 0 : 1;
            long before = health(players) + health(computers);
            while (next[0] < players.size() || next[1] < computers.size()) {
                List<Unit> order = side == 0 ? players : computers;
                if (next[side] == order.size()) {
                    side = 1 - side;
                    continue;
                }
                Unit actor = order.get(next[side]++);
                if (!actor.isAlive()) {
                    continue; // Погибший не расходует ход своей стороны.
                }
                Unit target = actor.getProgram().attack();
                printBattleLog.printBattleLog(actor, target);
                if (!actor.isAlive()) {
                    alive[side]--;
                }
                if (target != null && target != actor && !target.isAlive()) {
                    alive[1 - side]--;
                }
                if (alive[0] == 0 || alive[1] == 0) {
                    return;
                }
                side = 1 - side;
            }
            // В штатных программах урон необратим, а перемещение временное.
            if (alive[0] == players.size() && alive[1] == computers.size()
                    && before == health(players) + health(computers)) {
                return;
            }
        }
    }

    private static void prepare(List<Unit> order) {
        order.removeIf(unit -> !unit.isAlive());
        order.sort(Comparator.comparingInt(Unit::getBaseAttack).reversed());
    }

    private static long health(List<Unit> units) {
        long sum = 0;
        for (Unit unit : units) {
            sum += unit.getHealth();
        }
        return sum;
    }
}
