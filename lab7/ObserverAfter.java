// Код «после» (Вариант 2 — Локомотивное депо): выдача локомотива из ремонта по паттерну Observer.
import java.util.ArrayList;
import java.util.List;

public class ObserverAfter {

    private static int failedChecks = 0;

    public static void main(String[] args) {

        LocomotiveDepot depot = new LocomotiveDepot("ТЧ-8 Гомель");
        List<String> deliveryOrder = new ArrayList<>();

        DepotBoardListener depotBoard = new DepotBoardListener(deliveryOrder);
        RepairLogListener repairLog = new RepairLogListener(deliveryOrder);
        DispatchNotifierListener dispatchNotifier = new DispatchNotifierListener(deliveryOrder);

        depot.addListener(depotBoard);
        depot.addListener(repairLog);
        depot.addListener(dispatchNotifier);

        System.out.println("--- Событие 1: выдача локомотива из ремонта (3 подписчика) ---");
        depot.releaseLocomotive("ТЭП70-0312", "ТО-2");

        System.out.println("Порядок получения события подписчиками: " + deliveryOrder);

        // Проверка 1: после одного события журнал получил ровно одну запись
        check("после одного события журнал получил ровно 1 запись",
                repairLog.getEntries().size() == 1);

        // Проверка 3: все подписчики получили одно и то же событие
        String expectedToken = "ТЭП70-0312 (ТО-2)";
        check("все 3 подписчика получили одинаковое событие",
                depotBoard.getLastMessage().contains(expectedToken)
                        && repairLog.getEntries().get(0).contains(expectedToken)
                        && dispatchNotifier.getSentAlerts().get(0).contains(expectedToken));

        // Отписываем рассылку дежурному и добавляем четвёртого наблюдателя (АСУ ТОР)
        depot.removeListener(dispatchNotifier);
        AsuTransferListener asuTransfer = new AsuTransferListener(deliveryOrder);
        depot.addListener(asuTransfer);

        deliveryOrder.clear();
        System.out.println();
        System.out.println("--- Событие 2: после отписки рассылки и подключения АСУ ТОР ---");
        depot.releaseLocomotive("2ТЭ10М-1184", "ТР-1");

        System.out.println("Порядок получения события подписчиками: " + deliveryOrder);

        // Проверка 2: после отписки наблюдателя его записи больше не появляются
        check("после отписки рассылки новые уведомления ей не приходят",
                dispatchNotifier.getSentAlerts().size() == 1);

        // Проверка 4: четвёртый наблюдатель (АСУ ТОР) добавлен без правки LocomotiveDepot
        check("четвёртый наблюдатель (АСУ ТОР) получил событие без правки LocomotiveDepot",
                asuTransfer.getExportedEvents().size() == 1
                        && asuTransfer.getExportedEvents().get(0).contains("2ТЭ10М-1184 (ТР-1)"));

        // Проверка порядка уведомлений (соответствует порядку подписки в ArrayList)
        check("уведомления доставляются в порядке подписки",
                deliveryOrder.size() == 3
                        && "Табло депо".equals(deliveryOrder.get(0))
                        && "Журнал ремонта".equals(deliveryOrder.get(1))
                        && "АСУ ТОР".equals(deliveryOrder.get(2)));

        if (failedChecks > 0) {
            throw new AssertionError("не пройдено проверок: " + failedChecks);
        }
        System.out.println();
        System.out.println("Все проверки пройдены.");
    }

    static void check(String checkName, boolean passed) {
        System.out.println((passed ? "[OK]   " : "[FAIL] ") + checkName);
        if (!passed) {
            failedChecks++;
        }
    }
}

// --- участники паттерна Observer ---

/** Наблюдатель: интерфейс получателя события выдачи локомотива из ремонта. */
interface ReleaseListener {
    void onLocomotiveReleased(String depotName, String locomotiveNumber, String repairType);
}

/** Субъект: локомотивное депо, не зависящее от конкретных получателей уведомлений. */
class LocomotiveDepot {

    private final String depotName;
    private final List<ReleaseListener> listeners = new ArrayList<>();

    LocomotiveDepot(String depotName) {
        this.depotName = depotName;
    }

    public void addListener(ReleaseListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(ReleaseListener listener) {
        listeners.remove(listener);
    }

    public void releaseLocomotive(String locomotiveNumber, String repairType) {
        for (int i = 0; i < listeners.size(); i++) {
            listeners.get(i).onLocomotiveReleased(depotName, locomotiveNumber, repairType);
        }
    }
}

class DepotBoardListener implements ReleaseListener {
    private final List<String> deliveryOrder;
    private String lastMessage = "";

    DepotBoardListener(List<String> deliveryOrder) {
        this.deliveryOrder = deliveryOrder;
    }

    public void onLocomotiveReleased(String depotName, String locomotiveNumber, String repairType) {
        deliveryOrder.add("Табло депо");
        lastMessage = "[табло]    " + depotName + ": локомотив " + locomotiveNumber + " (" + repairType + ") выдан из ремонта";
        System.out.println(lastMessage);
    }

    public String getLastMessage() {
        return lastMessage;
    }
}

class RepairLogListener implements ReleaseListener {
    private final List<String> deliveryOrder;
    private final List<String> entries = new ArrayList<>();

    RepairLogListener(List<String> deliveryOrder) {
        this.deliveryOrder = deliveryOrder;
    }

    public void onLocomotiveReleased(String depotName, String locomotiveNumber, String repairType) {
        deliveryOrder.add("Журнал ремонта");
        String entry = depotName + " | выдан " + locomotiveNumber + " (" + repairType + ")";
        entries.add(entry);
        System.out.println("[журнал]   Запись #" + entries.size() + ": " + entry);
    }

    public List<String> getEntries() {
        return entries;
    }
}

class DispatchNotifierListener implements ReleaseListener {
    private final List<String> deliveryOrder;
    private final List<String> sentAlerts = new ArrayList<>();

    DispatchNotifierListener(List<String> deliveryOrder) {
        this.deliveryOrder = deliveryOrder;
    }

    public void onLocomotiveReleased(String depotName, String locomotiveNumber, String repairType) {
        deliveryOrder.add("Рассылка дежурному");
        String alert = "Дежурному по " + depotName + ": готов локомотив " + locomotiveNumber + " (" + repairType + ")";
        sentAlerts.add(alert);
        System.out.println("[рассылка] " + alert);
    }

    public List<String> getSentAlerts() {
        return sentAlerts;
    }
}

/** Четвёртый наблюдатель: передача данных в АСУ ТОР без правки LocomotiveDepot. */
class AsuTransferListener implements ReleaseListener {
    private final List<String> deliveryOrder;
    private final List<String> exportedEvents = new ArrayList<>();

    AsuTransferListener(List<String> deliveryOrder) {
        this.deliveryOrder = deliveryOrder;
    }

    public void onLocomotiveReleased(String depotName, String locomotiveNumber, String repairType) {
        deliveryOrder.add("АСУ ТОР");
        String payload = "ASU_EVENT;DEPOT=" + depotName + ";LOCO=" + locomotiveNumber + " (" + repairType + ")";
        exportedEvents.add(payload);
        System.out.println("[АСУ ТОР]  Отправлено: " + payload);
    }

    public List<String> getExportedEvents() {
        return exportedEvents;
    }
}
