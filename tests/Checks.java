import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.Program;
import programs.*;

import java.util.*;
import java.util.function.Supplier;

public class Checks {
    private static void check(boolean ok, String label) {
        if (!ok) {
            throw new AssertionError(label);
        }
    }

    private static Unit unit(String name, int attack, int x, int y) {
        return new Unit(name, name, 10, attack, 5, "Melee", Map.of(), Map.of(), x, y);
    }

    private static void generation() {
        var generator = new GeneratePresetImpl();
        Unit a = unit("A", 10, 0, 0);
        Unit b = unit("B", 5, 0, 0);
        a.setCost(10);
        b.setHealth(6);
        check(generator.generate(List.of(a, b), 10).getUnits().size() == 2, "health ratio");
        a.setBaseAttack(11);
        check(generator.generate(List.of(b, a), 10).getUnits().size() == 1, "attack ratio");
        for (int budget = 0; budget <= 200; budget++) {
            Army army = generator.generate(List.of(b, a, a), budget);
            Set<String> names = new HashSet<>();
            Set<Integer> cells = new HashSet<>();
            int sum = 0;
            int first = Math.min(11, budget / 10);
            int second = Math.min(11, (budget - 10 * first) / 5);
            for (Unit u : army.getUnits()) {
                int x = u.getxCoordinate(), y = u.getyCoordinate();
                check(x >= 0 && x < 3 && y >= 0 && y < 21, "deployment");
                check(cells.add(x * 21 + y) && names.add(u.getName()), "duplicate");
                check(u.isAlive() && u != a && u != b, "copy");
                sum += u.getCost();
            }
            check(sum == army.getPoints() && sum == first * 10 + second * 5, "points");
            check(names.size() == first + second, "limit");
        }
    }

    private static void targets() {
        var finder = new SuitableForAttackUnitsFinderImpl();
        Unit back = unit("a", 1, 0, 4), front = unit("b", 1, 2, 4);
        Unit alone = unit("c", 1, 0, 20);
        var columns = List.of(List.of(front), List.<Unit>of(), List.of(alone, back));
        check(finder.getSuitableUnits(columns, true).equals(List.of(front, alone)), "left");
        front.setAlive(false);
        check(finder.getSuitableUnits(columns, true).equals(List.of(back, alone)), "uncovered");
        check(finder.getSuitableUnits(List.of(List.of(front)), true).isEmpty(), "dead");
        front.setAlive(true);
        front.setxCoordinate(26);
        back.setxCoordinate(24);
        check(finder.getSuitableUnits(columns, false).equals(List.of(back, alone)), "right");
        check(finder.getSuitableUnits(List.of(), false).isEmpty(), "empty");
    }

    private static void action(Unit u, Supplier<Unit> attack) {
        u.setProgram(new Program(u, null, null, null) {
            public Unit attack() {
                return attack.get();
            }
        });
    }

    private static Unit kill(Unit u) {
        u.setAlive(false);
        return u;
    }

    private static List<String> fight(List<Unit> a, List<Unit> b) throws Exception {
        var simulator = new SimulateBattleImpl();
        var field = simulator.getClass().getDeclaredField("printBattleLog");
        field.setAccessible(true);
        List<String> log = new ArrayList<>();
        field.set(simulator, (PrintBattleLog) (actor, target) -> log.add(actor.getName()));
        simulator.simulate(new Army(a), new Army(b));
        return log;
    }

    private static void battle() throws Exception {
        Unit a = unit("a", 8, 0, 0), b = unit("b", 2, 0, 0);
        Unit c = unit("c", 9, 0, 0), d = unit("d", 3, 0, 0);
        action(c, () -> kill(a));
        action(b, () -> kill(c));
        action(d, () -> kill(b));
        check(fight(List.of(b, a), List.of(d, c)).equals(List.of("c", "b", "d")), "casualty");
        check(fight(List.of(), List.of(d)).isEmpty(), "no army");
        a.setAlive(true);
        b.setAlive(true);
        action(a, () -> null);
        action(b, () -> null);
        action(d, () -> null);
        check(fight(List.of(b, a), List.of(d)).equals(List.of("a", "d", "b")), "passes");
        action(a, () -> {
            d.setHealth(d.getHealth() - 5);
            return d.getHealth() == 0 ? kill(d) : d;
        });
        check(fight(List.of(a, b), List.of(d)).equals(List.of("a", "d", "b", "a")), "rounds");
        d.setAlive(true);
        action(a, () -> {
            kill(a);
            return kill(d);
        });
        check(fight(List.of(a), List.of(d)).size() == 1 && !a.isAlive() && !d.isAlive(), "draw");
        List<Unit> large = new ArrayList<>();
        Random random = new Random(7);
        for (int i = 0; i < 20000; i++) {
            Unit u = unit("u", random.nextInt(), 0, 0);
            action(u, () -> null);
            large.add(u);
        }
        check(fight(large.subList(0, 9000), large.subList(9000, 20000)).size() == 20000, "load");
    }

    // Независимая проверка длины алгоритмом Дейкстры на двумерной сетке.
    private static int distance(boolean[][] wall, int x, int y, int tx, int ty) {
        record Step(int x, int y, int cost) {}
        var heap = new PriorityQueue<>(Comparator.comparingInt(Step::cost));
        boolean[][] seen = new boolean[27][21];
        heap.add(new Step(x, y, 0));
        while (!heap.isEmpty()) {
            Step s = heap.remove();
            if (seen[s.x][s.y]) {
                continue;
            }
            seen[s.x][s.y] = true;
            if (s.x == tx && s.y == ty) {
                return s.cost;
            }
            for (int i = s.x - 1; i <= s.x + 1; i++) {
                for (int j = s.y - 1; j <= s.y + 1; j++) {
                    if (i >= 0 && i < 27 && j >= 0 && j < 21 && !wall[i][j] && !seen[i][j]) {
                        heap.add(new Step(i, j, s.cost + 1));
                    }
                }
            }
        }
        return -1;
    }

    private static void paths() {
        var finder = new UnitTargetPathFinderImpl();
        Random random = new Random(42);
        for (int test = 0; test < 1000; test++) {
            int x = random.nextInt(27), y = random.nextInt(21);
            int tx = random.nextInt(27), ty = random.nextInt(21);
            Unit a = unit("a", 1, x, y), b = unit("b", 1, tx, ty);
            boolean[][] wall = new boolean[27][21];
            List<Unit> all = new ArrayList<>(List.of(a, b));
            for (int i = 0; i < 27; i++) {
                for (int j = 0; j < 21; j++) {
                    if ((x == i && y == j) || (tx == i && ty == j)) {
                        continue;
                    }
                    if (random.nextInt(100) < test % 90) {
                        Unit obstacle = unit("o", 1, i, j);
                        obstacle.setAlive(random.nextInt(10) != 0);
                        all.add(obstacle);
                        wall[i][j] = obstacle.isAlive();
                    }
                }
            }
            List<Edge> path = finder.getTargetPath(a, b, all);
            check(path.size() == distance(wall, x, y, tx, ty) + 1, "length " + test);
            for (int i = 0; i < path.size(); i++) {
                Edge e = path.get(i);
                int step = Math.max(Math.abs(x - e.getX()), Math.abs(y - e.getY()));
                check(step == (i == 0 ? 0 : 1), "step");
                x = e.getX();
                y = e.getY();
                check(!wall[x][y], "blocked");
            }
            check(path.isEmpty() || (x == tx && y == ty), "end");
        }
    }

    public static void main(String[] args) throws Exception {
        generation();
        targets();
        battle();
        paths();
        System.out.println("OK: generation, targets, battle, 1000 maps");
    }
}
