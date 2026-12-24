import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.computer.ComputerKnightProgram;
import com.battle.heroes.army.programs.user.UserKnightProgram;
import com.battle.heroes.loader.ClassLoader;
import com.battle.heroes.util.GameSpeedUtil;
import java.util.List;
import java.util.Map;

public class GameCheck {
    public static void main(String[] args) throws Exception {
        var battle = ClassLoader.getSimulateBattle();
        var generator = ClassLoader.getGeneratePreset();
        var finder = ClassLoader.getSuitableForAttackUnitsFinder();
        var paths = ClassLoader.getUnitTargetPathFinder();
        Unit player = new Unit("P", "Knight", 20, 10, 10, "Melee", Map.of(), Map.of(), 26, 0);
        Army left = generator.generate(List.of(player), 10);
        Army right = new Army(List.of(player));
        Unit enemy = left.getUnits().get(0);
        var speed = new GameSpeedUtil(0);
        player.setProgram(new UserKnightProgram(player, right, left, speed, finder, paths));
        enemy.setProgram(new ComputerKnightProgram(enemy, left, right, speed, finder, paths));
        var field = battle.getClass().getDeclaredField("printBattleLog");
        field.setAccessible(true);
        int[] turns = {0};
        field.set(battle, (PrintBattleLog) (a, b) -> turns[0]++);
        battle.simulate(right, left);
        if (turns[0] != 3 || enemy.isAlive() || player.getHealth() != 10) {
            throw new AssertionError("Unexpected battle result: " + turns[0]);
        }
        System.out.println("Game loader and knight duel OK");
    }
}
