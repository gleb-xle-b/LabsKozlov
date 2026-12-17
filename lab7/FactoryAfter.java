// Код «после» (Вариант 2 — Локомотивное депо): виды ремонта создаются через Factory Method.
import java.util.LinkedHashMap;
import java.util.Map;

public class FactoryAfter {

    private static int failedChecks = 0;

    public static void main(String[] args) {

        // Реестр создателей видов ремонта: вызывающий код не выполняет ветвление по типу
        Map<String, RepairCreator> repairCreators = new LinkedHashMap<>();
        repairCreators.put("ТО-2", new TO2RepairCreator());
        repairCreators.put("ТР-1", new TR1RepairCreator());
        repairCreators.put("ТР-2", new TR2RepairCreator());

        System.out.println("--- Планирование ремонтов в локомотивном депо (Вариант 2) ---");
        LocomotiveRepair to2Repair = repairCreators.get("ТО-2").createRepair("ТЭП70-0312", 4.5);
        LocomotiveRepair tr1Repair = repairCreators.get("ТР-1").createRepair("2ТЭ10М-1184", 18.0);
        LocomotiveRepair tr2Repair = repairCreators.get("ТР-2").createRepair("ЧМЭ3-4520", 48.0);

        System.out.println(to2Repair.description());
        System.out.println(tr1Repair.description());
        System.out.println(tr2Repair.description());

        // Добавление четвёртого вида ремонта (КР-1) новым классом без правки существующих
        RepairCreator kr1Creator = new KR1RepairCreator();
        LocomotiveRepair kr1Repair = kr1Creator.createRepair("БС-009", 120.0);
        System.out.println(kr1Repair.description());

        System.out.println();
        System.out.println("--- Самопроверка Factory Method ---");

        check("описание ТО-2 не пустое и содержит норму часов",
                !to2Repair.description().isEmpty() && to2Repair.description().contains("4.5"));
        check("описание ТР-1 не пустое и содержит норму часов",
                !tr1Repair.description().isEmpty() && tr1Repair.description().contains("18.0"));
        check("описание ТР-2 не пустое и содержит норму часов",
                !tr2Repair.description().isEmpty() && tr2Repair.description().contains("48.0"));

        check("создатель ТО-2 возвращает объект MaintenanceTO2",
                to2Repair instanceof MaintenanceTO2 && "ТО-2".equals(to2Repair.repairCode()));
        check("создатель ТР-1 возвращает объект CurrentRepairTR1",
                tr1Repair instanceof CurrentRepairTR1 && "ТР-1".equals(tr1Repair.repairCode()));
        check("создатель ТР-2 возвращает объект CurrentRepairTR2",
                tr2Repair instanceof CurrentRepairTR2 && "ТР-2".equals(tr2Repair.repairCode()));

        check("четвёртый вид ремонта (КР-1) работает наравне с базовыми",
                kr1Repair instanceof CapitalRepairKR1
                        && "КР-1".equals(kr1Repair.repairCode())
                        && kr1Repair.normHours() == 120.0
                        && kr1Repair.description().contains("БС-009"));

        assertAllChecksPassed();
        System.out.println();
        System.out.println("Все проверки пройдены.");
    }

    static void assertAllChecksPassed() {
        if (failedChecks > 0) {
            throw new AssertionError("не пройдено проверок: " + failedChecks);
        }
    }

    static void check(String checkName, boolean passed) {
        System.out.println((passed ? "[OK]   " : "[FAIL] ") + checkName);
        if (!passed) {
            failedChecks++;
        }
    }
}

// --- участники паттерна Factory Method ---

/** Продукт: общий интерфейс любого вида ремонта локомотива. */
interface LocomotiveRepair {
    String repairCode();
    String locomotiveNumber();
    double normHours();
    String description();
}

/** Создатель: объявляет фабричный метод создания вида ремонта. */
abstract class RepairCreator {
    public abstract LocomotiveRepair createRepair(String locomotiveNumber, double normHours);
}

class MaintenanceTO2 implements LocomotiveRepair {
    private final String locomotiveNumber;
    private final double normHours;

    MaintenanceTO2(String locomotiveNumber, double normHours) {
        this.locomotiveNumber = locomotiveNumber;
        this.normHours = normHours;
    }

    public String repairCode() {
        return "ТО-2";
    }

    public String locomotiveNumber() {
        return locomotiveNumber;
    }

    public double normHours() {
        return normHours;
    }

    public String description() {
        return "ТО-2 (техническое обслуживание) локомотива " + locomotiveNumber
                + ": трудоёмкость " + normHours + " ч, экипировка и осмотр узлов";
    }
}

class CurrentRepairTR1 implements LocomotiveRepair {
    private final String locomotiveNumber;
    private final double normHours;

    CurrentRepairTR1(String locomotiveNumber, double normHours) {
        this.locomotiveNumber = locomotiveNumber;
        this.normHours = normHours;
    }

    public String repairCode() {
        return "ТР-1";
    }

    public String locomotiveNumber() {
        return locomotiveNumber;
    }

    public double normHours() {
        return normHours;
    }

    public String description() {
        return "ТР-1 (текущий ремонт 1-го объёма) локомотива " + locomotiveNumber
                + ": трудоёмкость " + normHours + " ч, проверка тележек и тормозного оборудования";
    }
}

class CurrentRepairTR2 implements LocomotiveRepair {
    private final String locomotiveNumber;
    private final double normHours;

    CurrentRepairTR2(String locomotiveNumber, double normHours) {
        this.locomotiveNumber = locomotiveNumber;
        this.normHours = normHours;
    }

    public String repairCode() {
        return "ТР-2";
    }

    public String locomotiveNumber() {
        return locomotiveNumber;
    }

    public double normHours() {
        return normHours;
    }

    public String description() {
        return "ТР-2 (текущий ремонт 2-го объёма) локомотива " + locomotiveNumber
                + ": трудоёмкость " + normHours + " ч, выкатка колёсных пар и ревизия ТЭД";
    }
}

/** Четвёртый продукт (расширение без правки существующих классов). */
class CapitalRepairKR1 implements LocomotiveRepair {
    private final String locomotiveNumber;
    private final double normHours;

    CapitalRepairKR1(String locomotiveNumber, double normHours) {
        this.locomotiveNumber = locomotiveNumber;
        this.normHours = normHours;
    }

    public String repairCode() {
        return "КР-1";
    }

    public String locomotiveNumber() {
        return locomotiveNumber;
    }

    public double normHours() {
        return normHours;
    }

    public String description() {
        return "КР-1 (капитальный ремонт) локомотива " + locomotiveNumber
                + ": трудоёмкость " + normHours + " ч, полная разборка и восстановление ресурса";
    }
}

class TO2RepairCreator extends RepairCreator {
    public LocomotiveRepair createRepair(String locomotiveNumber, double normHours) {
        return new MaintenanceTO2(locomotiveNumber, normHours);
    }
}

class TR1RepairCreator extends RepairCreator {
    public LocomotiveRepair createRepair(String locomotiveNumber, double normHours) {
        return new CurrentRepairTR1(locomotiveNumber, normHours);
    }
}

class TR2RepairCreator extends RepairCreator {
    public LocomotiveRepair createRepair(String locomotiveNumber, double normHours) {
        return new CurrentRepairTR2(locomotiveNumber, normHours);
    }
}

/** Четвёртый создатель (добавлен новым классом без изменения прежнего кода). */
class KR1RepairCreator extends RepairCreator {
    public LocomotiveRepair createRepair(String locomotiveNumber, double normHours) {
        return new CapitalRepairKR1(locomotiveNumber, normHours);
    }
}
