package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    // Направления движения (включая диагональ)
    private static final int[] dx = { -1, -1, -1, 0, 0, 1, 1, 1 };
    private static final int[] dy = { -1, 0, 1, -1, 1, -1, 0, 1 };

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        if (attackUnit == null || targetUnit == null) {
            return new ArrayList<>();
        }

        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int endX = targetUnit.getxCoordinate();
        int endY = targetUnit.getyCoordinate();

        Set<String> blockedCells = new HashSet<>();
        if (existingUnitList != null) {
            for (Unit unit : existingUnitList) {
                if (unit != null && unit.isAlive()) {
                    int x = unit.getxCoordinate();
                    int y = unit.getyCoordinate();
                    if (!(x == startX && y == startY) && !(x == endX && y == endY)) {
                        blockedCells.add(x + "," + y);
                    }
                }
            }
        }

        // BFS для поиска кратчайшего пути
        Queue<Cell> queue = new LinkedList<>();
        Map<String, Cell> visited = new HashMap<>();
        Cell startCell = new Cell(startX, startY, null);
        queue.offer(startCell);
        visited.put(startX + "," + startY, startCell);

        while (!queue.isEmpty()) {
            Cell current = queue.poll();

            if (current.x == endX && current.y == endY) {

                List<Edge> path = new ArrayList<>();
                Cell pathCell = current;
                while (pathCell != null) {
                    path.add(0, new Edge(pathCell.x, pathCell.y));
                    pathCell = pathCell.parent;
                }
                return path;
            }

            for (int i = 0; i < dx.length; i++) {
                int newX = current.x + dx[i];
                int newY = current.y + dy[i];

                if (newX < 0 || newX >= WIDTH || newY < 0 || newY >= HEIGHT) {
                    continue;
                }

                String key = newX + "," + newY;

                if (blockedCells.contains(key)) {
                    continue;
                }

                if (!visited.containsKey(key)) {
                    Cell newCell = new Cell(newX, newY, current);
                    visited.put(key, newCell);
                    queue.offer(newCell);
                }
            }
        }

        return new ArrayList<>();
    }

    private static class Cell {
        int x;
        int y;
        Cell parent;

        Cell(int x, int y, Cell parent) {
            this.x = x;
            this.y = y;
            this.parent = parent;
        }
    }
}
