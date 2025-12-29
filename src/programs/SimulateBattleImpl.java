package programs;

import com.battle.heroes.army.Army;
import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.PrintBattleLog;
import com.battle.heroes.army.programs.SimulateBattle;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class SimulateBattleImpl implements SimulateBattle {
    private PrintBattleLog printBattleLog; // Позволяет логировать. Использовать после каждой атаки юнита

    public void setPrintBattleLog(PrintBattleLog printBattleLog) {
        this.printBattleLog = printBattleLog;
    }

    @Override
    public void simulate(Army playerArmy, Army computerArmy) throws InterruptedException {
        while (hasAliveUnits(playerArmy) && hasAliveUnits(computerArmy)) {
            // Получаем списки живых юнитов из обеих армий
            List<Unit> playerUnits = getAliveUnits(playerArmy);
            List<Unit> computerUnits = getAliveUnits(computerArmy);

            // Объединяем все живые юниты
            List<Unit> allUnits = new ArrayList<>();
            allUnits.addAll(playerUnits);
            allUnits.addAll(computerUnits);

            // Сортируем по убыванию атаки
            allUnits.sort((u1, u2) -> Integer.compare(u2.getBaseAttack(), u1.getBaseAttack()));

            // Каждый юнит делает ход
            for (Unit unit : allUnits) {
                // Проверяем, что юнит еще жив (мог погибнуть в предыдущих ходах этого раунда)
                if (!unit.isAlive()) {
                    continue;
                }

                // Проверяем, что обе армии еще имеют живых юнитов
                if (!hasAliveUnits(playerArmy) || !hasAliveUnits(computerArmy)) {
                    break;
                }

                // Юнит атакует
                Unit target = unit.getProgram().attack();

                // Логируем атаку
                if (printBattleLog != null && target != null) {
                    printBattleLog.printBattleLog(unit, target);
                }
            }
        }
    }

    private boolean hasAliveUnits(Army army) {
        if (army == null || army.getUnits() == null) {
            return false;
        }
        return army.getUnits().stream().anyMatch(Unit::isAlive);
    }

    private List<Unit> getAliveUnits(Army army) {
        if (army == null || army.getUnits() == null) {
            return new ArrayList<>();
        }
        return army.getUnits().stream()
                .filter(Unit::isAlive)
                .collect(Collectors.toList());
    }

    private Army getUnitArmy(Unit unit, Army playerArmy, Army computerArmy) {
        if (playerArmy != null && playerArmy.getUnits() != null && playerArmy.getUnits().contains(unit)) {
            return playerArmy;
        }
        return computerArmy;
    }
}