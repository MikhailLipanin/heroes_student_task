package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.GeneratePreset;

import java.util.*;

public class GeneratePresetImpl implements GeneratePreset {

    @Override
    public Army generate(List<Unit> unitList, int maxPoints) {
        // Создаем список для хранения выбранных юнитов
        List<Unit> selectedUnits = new ArrayList<>();

        List<Unit> sortedUnits = new ArrayList<>(unitList);
        sortedUnits.sort((u1, u2) -> {
            double efficiency1 = (double) u1.getBaseAttack() / u1.getCost();
            double efficiency2 = (double) u2.getBaseAttack() / u2.getCost();

            if (Math.abs(efficiency1 - efficiency2) > 1e-9) {
                return Double.compare(efficiency2, efficiency1); // Убывание
            }

            // При равном attack/cost сравниваем health/cost
            double healthEfficiency1 = (double) u1.getHealth() / u1.getCost();
            double healthEfficiency2 = (double) u2.getHealth() / u2.getCost();
            return Double.compare(healthEfficiency2, healthEfficiency1); // Убывание
        });

        // Словарь для отслеживания количества юнитов каждого типа
        Map<String, Integer> unitTypeCount = new HashMap<>();
        int totalPoints = 0;

        // Жадный алгоритм: продолжаем добавлять юниты, пока можем
        boolean addedUnit = true;
        while (addedUnit) {
            addedUnit = false;

            // Пробуем добавить юнит каждого типа по порядку эффективности
            for (Unit unit : sortedUnits) {
                String unitType = unit.getUnitType();
                int currentCount = unitTypeCount.getOrDefault(unitType, 0);

                // максимум 11 юнитов каждого типа и общий лимит очков
                if (currentCount < 11 && totalPoints + unit.getCost() <= maxPoints) {
                    // Создаем копию юнита для добавления в армию
                    Unit newUnit = new Unit(
                            unit.getName(),
                            unit.getUnitType(),
                            unit.getBaseAttack(),
                            unit.getHealth(),
                            unit.getCost(),
                            unit.getAttackType(),
                            new HashMap<>(unit.getAttackBonuses()),
                            new HashMap<>(unit.getDefenceBonuses()),
                            unit.getxCoordinate(),
                            unit.getyCoordinate());
                    newUnit.setProgram(unit.getProgram());

                    selectedUnits.add(newUnit);
                    unitTypeCount.put(unitType, currentCount + 1);
                    totalPoints += unit.getCost();
                    addedUnit = true;
                }
            }
        }

        return new Army(selectedUnits);
    }
}