package ru.dudarev.queue.task2;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Queue;

public class ProductionTaskManagementSystem {

    private static final int MAX_PENDING_DURATION = 480;

    private final PriorityQueue<ProductionTask> priorityQueue;
    private final Deque<ProductionTask> urgentDeque;
    private final Queue<ProductionTask> assemblyLine;
    private final Deque<ProductionTask> maintenanceStack;

    private final Map<String, ProductionTask> allTasks;

    private List<ProductionTask> pausedUrgentTasks;
    private List<ProductionTask> pausedPriorityTasks;
    private List<ProductionTask> pausedAssemblyTasks;
    private List<ProductionTask> pausedMaintenanceTasks;

    private boolean paused;

    public ProductionTaskManagementSystem() {
        priorityQueue = new PriorityQueue<>();
        urgentDeque = new ArrayDeque<>();
        assemblyLine = new ArrayDeque<>();
        maintenanceStack = new ArrayDeque<>();

        allTasks = new LinkedHashMap<>();

        pausedUrgentTasks = new ArrayList<>();
        pausedPriorityTasks = new ArrayList<>();
        pausedAssemblyTasks = new ArrayList<>();
        pausedMaintenanceTasks = new ArrayList<>();

        paused = false;
    }

    public boolean addTask(ProductionTask task) {

        Objects.requireNonNull(task, "Задача не должна быть null");

        if (paused || task.getStatus() != TaskStatus.PENDING) {
            return false;
        }

        if (allTasks.containsKey(task.getTaskId())) {
            return false;
        }

        allTasks.put(task.getTaskId(), task);
        addToCorrectQueue(task);

        return true;
    }

    private void addToCorrectQueue(ProductionTask task) {
        if (task.getPriority() == TaskPriority.URGENT) {
            urgentDeque.offerFirst(task);
        } else if (task.getType() == TaskType.ASSEMBLY) {
            assemblyLine.offer(task);
        } else if (task.getType() == TaskType.MAINTENANCE) {
            maintenanceStack.offerFirst(task);
        } else {
            priorityQueue.offer(task);
        }
    }

    public boolean addUrgentTask(ProductionTask task) {
        Objects.requireNonNull(task, "Задача не должна быть null");

        if (paused || task.getStatus() != TaskStatus.PENDING) {
            return false;
        }

        if (allTasks.containsKey(task.getTaskId())) {
            return false;
        }

        allTasks.put(task.getTaskId(), task);
        urgentDeque.offerFirst(task);

        return true;
    }

    public ProductionTask processNextTask() {
        if (paused) {
            return null;
        }

        ProductionTask task;

        if (!urgentDeque.isEmpty()) {
            task = urgentDeque.pollFirst();
        } else if (!priorityQueue.isEmpty()) {
            task = priorityQueue.poll();
        } else if (!assemblyLine.isEmpty()) {
            task = assemblyLine.poll();
        } else {
            task = maintenanceStack.pollFirst();
        }

        startTask(task);

        return task;
    }

    public ProductionTask processAssemblyTask() {
        if (paused) {
            return null;
        }

        ProductionTask task = assemblyLine.poll();

        startTask(task);

        return task;
    }

    public ProductionTask processMaintenanceTask() {
        if (paused) {
            return null;
        }

        ProductionTask task = maintenanceStack.pollFirst();

        startTask(task);

        return task;
    }

    private void startTask(ProductionTask task) {
        if (task == null) {
            return;
        }

        task.setStatus(TaskStatus.IN_PROGRESS);
        task.setStartTime(LocalDateTime.now());
    }


    public boolean completeTask(String taskId) {
        Objects.requireNonNull(taskId, "ID задачи не должен быть null");

        ProductionTask task = allTasks.get(taskId);

        if (task == null || task.getStatus() != TaskStatus.IN_PROGRESS) {
            return false;
        }

        task.setStatus(TaskStatus.COMPLETED);
        task.setCompletedTime(LocalDateTime.now());

        return true;
    }

    public boolean escalateTask(String taskId) {
        Objects.requireNonNull(taskId, "ID задачи не должен быть null");

        ProductionTask task = allTasks.get(taskId);

        if (task == null || task.getStatus() != TaskStatus.PENDING || paused) {
            return false;
        }

        if (!removeFromQueues(task)) {
            return false;
        }

        urgentDeque.offerFirst(task);

        return true;
    }

    public boolean moveTaskToQueue(String taskId, String targetQueue) {
        Objects.requireNonNull(taskId, "ID задачи не должен быть null");
        Objects.requireNonNull(targetQueue, "Название очереди не должно быть null");

        if (paused) {
            return false;
        }

        ProductionTask task = allTasks.get(taskId);

        if (task == null || task.getStatus() != TaskStatus.PENDING) {
            return false;
        }

        String target = targetQueue.trim().toUpperCase(Locale.ROOT);

        if (!target.equals("PRIORITY")
                && !target.equals("ASSEMBLY")
                && !target.equals("MAINTENANCE")) {
            return false;
        }

        removeFromQueues(task);

        switch (target) {
            case "PRIORITY" -> priorityQueue.offer(task);
            case "ASSEMBLY" -> assemblyLine.offer(task);
            case "MAINTENANCE" -> maintenanceStack.offerFirst(task);
            default -> {
                return false;
            }
        }

        return true;
    }

    public boolean cancelTask(String taskId) {
        Objects.requireNonNull(taskId, "ID задачи не должен быть null");

        ProductionTask task = allTasks.get(taskId);

        if (task == null
                || task.getStatus() == TaskStatus.COMPLETED
                || task.getStatus() == TaskStatus.CANCELLED) {
            return false;
        }

        if (paused) {
            pausedUrgentTasks.remove(task);
            pausedPriorityTasks.remove(task);
            pausedAssemblyTasks.remove(task);
            pausedMaintenanceTasks.remove(task);
        } else {
            removeFromQueues(task);
        }

        task.setStatus(TaskStatus.CANCELLED);

        return true;
    }

    private boolean removeFromQueues(ProductionTask task) {
        boolean removed = false;

        removed |= urgentDeque.remove(task);
        removed |= priorityQueue.remove(task);
        removed |= assemblyLine.remove(task);
        removed |= maintenanceStack.remove(task);

        return removed;
    }

    public Map<String, Object> getSystemStatistics() {
        Map<String, Object> statistics = new LinkedHashMap<>();

        int urgentCount = urgentDeque.size();
        int priorityCount = priorityQueue.size();
        int assemblyCount = assemblyLine.size();
        int maintenanceCount = maintenanceStack.size();

        int pendingCount = urgentCount + priorityCount + assemblyCount + maintenanceCount;

        long pendingDuration = getPendingDuration();

        long completedCount = allTasks.values().stream()
                .filter(task -> task.getStatus() == TaskStatus.COMPLETED)
                .count();

        long inProgressCount = allTasks.values().stream()
                .filter(task -> task.getStatus() == TaskStatus.IN_PROGRESS)
                .count();

        long cancelledCount = allTasks.values().stream()
                .filter(task -> task.getStatus() == TaskStatus.CANCELLED)
                .count();

        statistics.put("Срочные задачи", urgentCount);
        statistics.put("Приоритетные задачи", priorityCount);
        statistics.put("Задачи сборки", assemblyCount);
        statistics.put("Задачи обслуживания", maintenanceCount);
        statistics.put("Всего ожидают обработки", pendingCount);
        statistics.put("В процессе", inProgressCount);
        statistics.put("Завершено", completedCount);
        statistics.put("Отменено", cancelledCount);
        statistics.put("Ожидаемая продолжительность работ (мин)", pendingDuration);
        statistics.put("Загрузка системы (%)", String.format("%.2f", pendingDuration * 100.0 / MAX_PENDING_DURATION));
        statistics.put("Система приостановлена", paused);

        statistics.put("Среднее время выполнения (сек)", String.format("%.2f", calculateAverageProcessingTime()));

        return statistics;
    }

    private long getPendingDuration() {
        long total = 0;

        for (ProductionTask task : getAllPendingTasks()) {
            total += task.getEstimatedDuration();
        }

        return total;
    }

    private double calculateAverageProcessingTime() {
        double totalSeconds = 0;
        int count = 0;

        for (ProductionTask task : allTasks.values()) {
            if (task.getStatus() == TaskStatus.COMPLETED
                    && task.getStartTime() != null
                    && task.getCompletedTime() != null) {

                totalSeconds += Duration.between(task.getStartTime(), task.getCompletedTime()).toMillis() / 1000.0;

                count++;
            }
        }

        return count == 0 ? 0.0 : totalSeconds / count;
    }

    public List<ProductionTask> getTasksByStatus(TaskStatus status) {
        Objects.requireNonNull(status, "Статус не должен быть null");

        List<ProductionTask> result = new ArrayList<>();

        for (ProductionTask task : allTasks.values()) {
            if (task.getStatus() == status) {
                result.add(task);
            }
        }

        return result;
    }

    public String getProductionReport() {
        Map<String, Object> statistics = getSystemStatistics();

        return String.format(
                """
                ========================================
                ПРОИЗВОДСТВЕННЫЙ ОТЧЕТ
                ========================================
                Всего зарегистрировано задач: %d
                Ожидают обработки: %s
                В процессе: %s
                Завершено: %s
                Отменено: %s

                Срочные задачи: %s
                Приоритетные задачи: %s
                Конвейер сборки: %s
                Стек обслуживания: %s

                Ожидаемая продолжительность работ: %s мин
                Среднее время выполнения: %s сек
                Загрузка системы: %s%%
                Система приостановлена: %s
                ========================================
                """,
                allTasks.size(),
                statistics.get("Всего ожидают обработки"),
                statistics.get("В процессе"),
                statistics.get("Завершено"),
                statistics.get("Отменено"),
                statistics.get("Срочные задачи"),
                statistics.get("Приоритетные задачи"),
                statistics.get("Задачи сборки"),
                statistics.get("Задачи обслуживания"),
                statistics.get("Ожидаемая продолжительность работ (мин)"),
                statistics.get("Среднее время выполнения (сек)"),
                statistics.get("Загрузка системы (%)"),
                paused
        );
    }

    public void optimizeTaskDistribution() {
        if (paused) {
            return;
        }

        List<ProductionTask> assemblyTasks = new ArrayList<>(assemblyLine);

        assemblyTasks.sort(Comparator.comparing(ProductionTask::getCreatedTime));

        assemblyLine.clear();
        assemblyLine.addAll(assemblyTasks);

        List<ProductionTask> priorityTasks = new ArrayList<>(priorityQueue);

        priorityQueue.clear();
        priorityQueue.addAll(priorityTasks);
    }

    public LocalDateTime getEstimatedCompletionTime() {
        long totalMinutes = 0;

        for (ProductionTask task : getAllPendingTasks()) {
            totalMinutes += task.getEstimatedDuration();
        }

        for (ProductionTask task : allTasks.values()) {
            if (task.getStatus() == TaskStatus.IN_PROGRESS) {
                totalMinutes += task.getEstimatedDuration();
            }
        }

        return LocalDateTime.now().plusMinutes(totalMinutes);
    }

    public boolean canAcceptNewTask(int estimatedDuration) {
        if (paused || estimatedDuration <= 0) {
            return false;
        }

        return getPendingDuration() + estimatedDuration <= MAX_PENDING_DURATION;
    }

    public void pauseAllTasks() {
        if (paused) {
            return;
        }

        pausedUrgentTasks = new ArrayList<>(urgentDeque);
        pausedPriorityTasks = new ArrayList<>(priorityQueue);
        pausedAssemblyTasks = new ArrayList<>(assemblyLine);
        pausedMaintenanceTasks = new ArrayList<>(maintenanceStack);

        urgentDeque.clear();
        priorityQueue.clear();
        assemblyLine.clear();
        maintenanceStack.clear();

        paused = true;
    }

    public void resumeAllTasks() {
        if (!paused) {
            return;
        }

        urgentDeque.addAll(pausedUrgentTasks);
        priorityQueue.addAll(pausedPriorityTasks);
        assemblyLine.addAll(pausedAssemblyTasks);
        maintenanceStack.addAll(pausedMaintenanceTasks);

        pausedUrgentTasks.clear();
        pausedPriorityTasks.clear();
        pausedAssemblyTasks.clear();
        pausedMaintenanceTasks.clear();

        paused = false;
    }

    public int cleanupCompletedTasks() {
        int initialSize = allTasks.size();

        allTasks.values().removeIf(task -> task.getStatus() == TaskStatus.COMPLETED);

        return initialSize - allTasks.size();
    }

    private List<ProductionTask> getAllPendingTasks() {
        List<ProductionTask> result = new ArrayList<>();

        result.addAll(urgentDeque);
        result.addAll(priorityQueue);
        result.addAll(assemblyLine);
        result.addAll(maintenanceStack);

        return result;
    }

    public boolean isPaused() {
        return paused;
    }

    public static void main(String[] args) {

        ProductionTaskManagementSystem system = new ProductionTaskManagementSystem();

        System.out.println("========================================");
        System.out.println(" СИСТЕМА УПРАВЛЕНИЯ ПРОИЗВОДСТВОМ");
        System.out.println("========================================");


        ProductionTask task1 = new ProductionTask(
                "T001", "Сборка продукта A",
                TaskType.ASSEMBLY, TaskPriority.NORMAL, 120
        );

        ProductionTask task2 = new ProductionTask(
                "T002", "Срочный ремонт станка",
                TaskType.MAINTENANCE, TaskPriority.URGENT, 60
        );

        ProductionTask task3 = new ProductionTask(
                "T003", "Контроль качества партии",
                TaskType.QUALITY_CHECK, TaskPriority.HIGH, 45
        );

        ProductionTask task4 = new ProductionTask(
                "T004", "Упаковка готовой продукции",
                TaskType.PACKAGING, TaskPriority.NORMAL, 90
        );

        ProductionTask task5 = new ProductionTask(
                "T005", "Техническое обслуживание линии",
                TaskType.MAINTENANCE, TaskPriority.NORMAL, 80
        );

        ProductionTask task6 = new ProductionTask(
                "T006", "Отгрузка готовой продукции",
                TaskType.SHIPPING, TaskPriority.LOW, 30
        );

        ProductionTask task7 = new ProductionTask(
                "T007", "Сборка продукта B",
                TaskType.ASSEMBLY, TaskPriority.HIGH, 100
        );

        System.out.println("\n1. ДОБАВЛЕНИЕ ЗАДАЧ");

        System.out.println("T001: " + system.addTask(task1));
        System.out.println("T002: " + system.addTask(task2));
        System.out.println("T003: " + system.addTask(task3));
        System.out.println("T004: " + system.addTask(task4));
        System.out.println("T005: " + system.addTask(task5));
        System.out.println("T006: " + system.addTask(task6));
        System.out.println("T007: " + system.addTask(task7));

        System.out.println("\n2. ДОБАВЛЕНИЕ СРОЧНОЙ ЗАДАЧИ");

        ProductionTask urgentTask = new ProductionTask(
                "T008", "Аварийная остановка линии",
                TaskType.MAINTENANCE, TaskPriority.NORMAL, 20
        );

        System.out.println("T008: " + system.addUrgentTask(urgentTask));

        System.out.println("\n3. ОБЩАЯ ОБРАБОТКА ЗАДАЧ");

        ProductionTask processed = system.processNextTask();
        System.out.println("Начата обработка: " + processed);

        System.out.println("\n4. ОБРАБОТКА СБОРОЧНОЙ ЗАДАЧИ");

        ProductionTask assembly = system.processAssemblyTask();
        System.out.println("Начата сборка: " + assembly);

        System.out.println("\n5. ОБРАБОТКА ТЕХНИЧЕСКОГО ОБСЛУЖИВАНИЯ");

        ProductionTask maintenance = system.processMaintenanceTask();
        System.out.println("Начато обслуживание: " + maintenance);

        System.out.println("\n6. ЭСКАЛАЦИЯ ЗАДАЧИ");

        System.out.println("T004: " + system.escalateTask("T004"));

        System.out.println("\n7. ПЕРЕМЕЩЕНИЕ ЗАДАЧЫ");

        System.out.println("T006 в очередь сборки: " + system.moveTaskToQueue("T006", "ASSEMBLY"));


        System.out.println("\n8. ОТМЕНА ЗАДАЧИ");

        System.out.println("T007: " + system.cancelTask("T007"));

        System.out.println("\n9. ЗАВЕРШЕНИЕ ЗАДАЧИ");

        System.out.println(processed.getTaskId() + ": " + system.completeTask(processed.getTaskId()));

        System.out.println("\n10. ЗАДАЧИ В ОЖИДАНИИ");

        for (ProductionTask task : system.getTasksByStatus(TaskStatus.PENDING)) {
            System.out.println(task);
        }

        System.out.println("\n11. СТАТИСТИКА СИСТЕМЫ");

        system.getSystemStatistics().forEach((key, value) -> System.out.println(key + ": " + value));

        System.out.println("\n12. ПРОИЗВОДСТВЕННЫЙ ОТЧЕТ");
        System.out.println(system.getProductionReport());

        System.out.println("\n13. ПРОГНОЗ ЗАВЕРШЕНИЯ");

        System.out.println("Ожидаемое завершение: " + system.getEstimatedCompletionTime());

        System.out.println("\n14. ПРОВЕРКА ВМЕСТИМОСТИ");

        System.out.println("Можно добавить задачу на 60 минут: " + system.canAcceptNewTask(60));

        System.out.println("Можно добавить задачу на 600 минут: " + system.canAcceptNewTask(600));

        System.out.println("\n15. ОПТИМИЗАЦИЯ РАСПРЕДЕЛЕНИЯ");

        system.optimizeTaskDistribution();

        system.getSystemStatistics().forEach((key, value) -> System.out.println(key + ": " + value));

        System.out.println("\n16. ПРИОСТАНОВКА СИСТЕМЫ");

        system.pauseAllTasks();

        System.out.println("Система приостановлена: " + system.isPaused());
        System.out.println("Обработка на паузе: " + system.processNextTask());

        System.out.println("\n17. ВОЗОБНОВЛЕНИЕ СИСТЕМЫ");

        system.resumeAllTasks();

        System.out.println("Система приостановлена: " + system.isPaused());

        System.out.println("\n18. ОЧИСТКА ЗАВЕРШЕННЫХ ЗАДАЧ");

        System.out.println("Удалено завершенных задач: " + system.cleanupCompletedTasks());

        System.out.println("\n19. ИТОГОВЫЙ ОТЧЕТ");

        System.out.println(system.getProductionReport());

        System.out.println("\n20. ПРОВЕРКА ГРАНИЧНЫХ СЛУЧАЕВ");

        System.out.println("Несуществующая задача для эскалации: " + system.escalateTask("T999"));

        System.out.println("Несуществующая задача для отмены: " + system.cancelTask("T999"));

        System.out.println("Обработка пустого стека обслуживания: " + system.processMaintenanceTask());

        System.out.println("\n========================================");
        System.out.println(" ПРОВЕРКА ЗАВЕРШЕНА");
        System.out.println("========================================");
    }
}

