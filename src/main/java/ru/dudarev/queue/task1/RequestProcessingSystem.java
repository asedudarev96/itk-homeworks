package ru.dudarev.queue.task1;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

public class RequestProcessingSystem {

    private final Queue<SupportRequest> normalQueue;
    private final PriorityQueue<SupportRequest> priorityQueue;
    private final Deque<SupportRequest> urgentDeque;
    private final List<SupportRequest> processedRequests;

    public RequestProcessingSystem() {
        normalQueue = new ArrayDeque<>();
        priorityQueue = new PriorityQueue<>();
        urgentDeque = new ArrayDeque<>();
        processedRequests = new ArrayList<>();
    }

    /**
     * Добавить заявку в соответствующую очередь.
     */
    public boolean addRequest(SupportRequest request) {

        Objects.requireNonNull(request, "Заявка не должна быть null");

        return switch (request.getPriority()) {
            case CRITICAL -> urgentDeque.offerFirst(request);
            case HIGH -> priorityQueue.offer(request);
            case NORMAL, LOW -> normalQueue.offer(request);
        };
    }

    /**
     * Добавить срочную заявку в начало Deque.
     */
    public boolean addUrgentRequest(SupportRequest request) {

        Objects.requireNonNull(request, "Заявка не должна быть null");

        return urgentDeque.offerFirst(request);
    }

    /**
     * Обработать следующую заявку.
     */
    public SupportRequest processNextRequest() {

        SupportRequest request;

        if (!urgentDeque.isEmpty()) {
            request = urgentDeque.pollFirst();

        } else if (!priorityQueue.isEmpty()) {
            request = priorityQueue.poll();

        } else {
            request = normalQueue.poll();
        }

        if (request != null) {
            request.setProcessedTime(LocalDateTime.now());
            processedRequests.add(request);
        }

        return request;
    }

    /**
     * Обработать заявку из конца срочной очереди.
     */
    public SupportRequest processLastRequest() {

        SupportRequest request = urgentDeque.pollLast();

        if (request != null) {
            request.setProcessedTime(LocalDateTime.now());
            processedRequests.add(request);
        }

        return request;
    }

    /**
     * Посмотреть следующую заявку без удаления.
     */
    public SupportRequest peekNextRequest() {

        if (!urgentDeque.isEmpty()) {
            return urgentDeque.peekFirst();
        }

        if (!priorityQueue.isEmpty()) {
            return priorityQueue.peek();
        }

        return normalQueue.peek();
    }

    /**
     * Вывести содержимое всех очередей.
     */
    public void displayAllQueues() {

        System.out.println("КРИТИЧЕСКИЕ И СРОЧНЫЕ ЗАЯВКИ:");

        if (urgentDeque.isEmpty()) {
            System.out.println("Очередь пуста");
        } else {
            urgentDeque.forEach(System.out::println);
        }

        System.out.println("\nПРИОРИТЕТНЫЕ ЗАЯВКИ:");

        if (priorityQueue.isEmpty()) {
            System.out.println("Очередь пуста");
        } else {
            priorityQueue.forEach(System.out::println);
        }

        System.out.println("\nОБЫЧНЫЕ ЗАЯВКИ:");

        if (normalQueue.isEmpty()) {
            System.out.println("Очередь пуста");
        } else {
            normalQueue.forEach(System.out::println);
        }
    }

    /**
     * Получить статистику по очередям.
     */
    public String getQueueStatistics() {

        int urgentCount = urgentDeque.size();
        int priorityCount = priorityQueue.size();
        int normalCount = normalQueue.size();

        int totalPending = urgentCount + priorityCount + normalCount;

        double averageWaitingTime = calculateAverageWaitingTime();

        return String.format(
                """
                Статистика заявок:
                Критические и срочные: %d
                Приоритетные: %d
                Обычные: %d
                Всего ожидают обработки: %d
                Уже обработано: %d
                Среднее время ожидания: %.2f секунд
                """,
                urgentCount,
                priorityCount,
                normalCount,
                totalPending,
                processedRequests.size(),
                averageWaitingTime
        );
    }

    /**
     * Рассчитать среднее время ожидания необработанных заявок.
     */
    private double calculateAverageWaitingTime() {

        List<SupportRequest> pendingRequests = getAllPendingRequests();

        if (pendingRequests.isEmpty()) {
            return 0.0;
        }

        LocalDateTime now = LocalDateTime.now();

        double totalSeconds = 0;

        for (SupportRequest request : pendingRequests) {

            double waitingSeconds = Duration.between(request.getCreatedTime(), now).toMillis() / 1000.0;

            totalSeconds += waitingSeconds;
        }

        return totalSeconds / pendingRequests.size();
    }

    /**
     * Получить все заявки определенного типа.
     */
    public List<SupportRequest> getRequestsByType(RequestType type) {

        Objects.requireNonNull(type, "Тип заявки не должен быть null");

        List<SupportRequest> result = new ArrayList<>();

        for (SupportRequest request : getAllPendingRequests()) {

            if (request.getType() == type) {
                result.add(request);
            }
        }

        return result;
    }

    /**
     * Найти самые старые необработанные заявки.
     */
    public List<SupportRequest> getOldestPendingRequests(int count) {

        if (count < 0) {
            throw new IllegalArgumentException("Количество заявок не может быть отрицательным");
        }

        List<SupportRequest> requests = getAllPendingRequests();

        requests.sort(Comparator.comparing(SupportRequest::getCreatedTime));

        return new ArrayList<>(requests.subList(0, Math.min(count, requests.size())));
    }

    /**
     * Собрать все необработанные заявки из трех очередей.
     */
    private List<SupportRequest> getAllPendingRequests() {

        List<SupportRequest> result = new ArrayList<>();

        result.addAll(urgentDeque);
        result.addAll(priorityQueue);
        result.addAll(normalQueue);

        return result;
    }

    /**
     * Переместить заявку из обычной очереди
     * в приоритетную очередь.
     */
    public boolean promoteRequest(String requestId) {

        Objects.requireNonNull(requestId, "ID не должен быть null");

        Iterator<SupportRequest> iterator = normalQueue.iterator();

        while (iterator.hasNext()) {

            SupportRequest request = iterator.next();

            if (request.getId().equals(requestId)) {

                iterator.remove();

                priorityQueue.offer(request);

                return true;
            }
        }

        return false;
    }

    /**
     * Удалить заявку из всех очередей.
     */
    public boolean removeRequest(String requestId) {

        Objects.requireNonNull(requestId, "ID не должен быть null");

        boolean removed = false;

        removed |= urgentDeque.removeIf(request -> request.getId().equals(requestId));

        removed |= priorityQueue.removeIf(request -> request.getId().equals(requestId));

        removed |= normalQueue.removeIf(request -> request.getId().equals(requestId));

        return removed;
    }

    /**
     * Очистить все очереди.
     */
    public void clearAllQueues() {

        urgentDeque.clear();
        priorityQueue.clear();
        normalQueue.clear();
    }

    /**
     * Получить отчет по эффективности обработки.
     */
    public String getProcessingReport() {

        int processedCount = processedRequests.size();

        double averageProcessingTime = 0.0;

        if (processedCount > 0) {

            double totalSeconds = 0;

            for (SupportRequest request : processedRequests) {

                double processingSeconds = Duration.between(
                        request.getCreatedTime(),
                        request.getProcessedTime()
                ).toMillis() / 1000.0;

                totalSeconds += processingSeconds;
            }

            averageProcessingTime = totalSeconds / processedCount;
        }

        return String.format(
                """
                ОТЧЕТ ПО ОБРАБОТКЕ ЗАЯВОК
                Всего обработано: %d
                Ожидают обработки: %d
                Среднее время от создания до обработки: %.3f секунд
                """,
                processedCount,
                getAllPendingRequests().size(),
                averageProcessingTime
        );
    }

    /**
     * Проверить наличие критических заявок.
     */
    public boolean hasCriticalRequests() {

        for (SupportRequest request : getAllPendingRequests()) {

            if (request.getPriority() == Priority.CRITICAL) {
                return true;
            }
        }

        return false;
    }

    public static void main(String[] args) {

        RequestProcessingSystem system = new RequestProcessingSystem();

        System.out.println("========================================");
        System.out.println(" СИСТЕМА ОБРАБОТКИ ЗАЯВОК");
        System.out.println("========================================");

        SupportRequest request1 = new SupportRequest(
                "REQ-001", "Алексей", RequestType.TECHNICAL_SUPPORT,
                Priority.NORMAL, "Не работает приложение"
        );

        SupportRequest request2 = new SupportRequest(
                "REQ-002", "Мария", RequestType.BILLING,
                Priority.HIGH, "Проблема с оплатой"
        );

        SupportRequest request3 = new SupportRequest(
                "REQ-003", "Иван", RequestType.BUG_REPORT,
                Priority.CRITICAL, "Критическая ошибка сервера"
        );

        SupportRequest request4 = new SupportRequest(
                "REQ-004", "Ольга", RequestType.FEATURE_REQUEST,
                Priority.LOW, "Добавить новую функцию"
        );

        SupportRequest request5 = new SupportRequest(
                "REQ-005", "Дмитрий", RequestType.TECHNICAL_SUPPORT,
                Priority.HIGH, "Ошибка авторизации"
        );

        System.out.println("\n1. ДОБАВЛЕНИЕ ЗАЯВОК");

        System.out.println("Добавлена REQ-001: " + system.addRequest(request1));
        System.out.println("Добавлена REQ-002: " + system.addRequest(request2));
        System.out.println("Добавлена REQ-003: " + system.addRequest(request3));
        System.out.println("Добавлена REQ-004: " + system.addRequest(request4));
        System.out.println("Добавлена REQ-005: " + system.addRequest(request5));

        System.out.println("\n2. ДОБАВЛЕНИЕ СРОЧНОЙ ЗАЯВКИ");

        SupportRequest urgentRequest = new SupportRequest("REQ-006", "Елена", RequestType.BUG_REPORT,
                Priority.NORMAL, "Срочно проверить работу сервиса"
        );

        System.out.println("Добавлена срочная заявка: " + system.addUrgentRequest(urgentRequest));

        System.out.println("\n3. СОДЕРЖИМОЕ ОЧЕРЕДЕЙ");
        system.displayAllQueues();

        System.out.println("\n4. СЛЕДУЮЩАЯ ЗАЯВКА");

        System.out.println("Следующая заявка: " + system.peekNextRequest());
        System.out.println("Повторная проверка: " + system.peekNextRequest());

        System.out.println("\n5. СТАТИСТИКА ОЧЕРЕДЕЙ");
        System.out.println(system.getQueueStatistics());

        System.out.println("\n6. ПОИСК ЗАЯВОК ПО ТИПУ");

        List<SupportRequest> technicalRequests = system.getRequestsByType(RequestType.TECHNICAL_SUPPORT);

        technicalRequests.forEach(System.out::println);

        System.out.println("\n7. ТРИ САМЫЕ СТАРЫЕ ЗАЯВКИ");

        List<SupportRequest> oldestRequests = system.getOldestPendingRequests(3);

        oldestRequests.forEach(System.out::println);

        System.out.println("\n8. ПОВЫШЕНИЕ ПРИОРИТЕТА");

        System.out.println("REQ-001 перемещена в приоритетную очередь: " + system.promoteRequest("REQ-001"));

        System.out.println("Несуществующая заявка: " + system.promoteRequest("REQ-999"));

        system.displayAllQueues();

        System.out.println("\n9. ПРОВЕРКА КРИТИЧЕСКИХ ЗАЯВОК");

        System.out.println("Есть критические заявки: " + system.hasCriticalRequests());

        SupportRequest lastUrgentRequest = new SupportRequest(
                "REQ-007", "Сергей", RequestType.TECHNICAL_SUPPORT,
                Priority.NORMAL, "Проверка обработки с конца Deque"
        );

        system.addUrgentRequest(lastUrgentRequest);

        System.out.println("\n10. ОБРАБОТКА СЛЕДУЮЩИХ ЗАЯВОК");

        SupportRequest processed1 = system.processNextRequest();
        System.out.println("Обработана: " + processed1);

        SupportRequest processed2 = system.processNextRequest();
        System.out.println("Обработана: " + processed2);

        System.out.println("\n11. ОБРАБОТКА ПОСЛЕДНЕЙ СРОЧНОЙ ЗАЯВКИ");

        SupportRequest processedLast = system.processLastRequest();
        System.out.println("Обработана с конца Deque: " + processedLast);

        System.out.println("\n12. УДАЛЕНИЕ ЗАЯВКИ");

        System.out.println("REQ-004 удалена: " + system.removeRequest("REQ-004"));

        System.out.println("Несуществующая заявка удалена: " + system.removeRequest("REQ-999"));

        System.out.println("\n13. ОЧЕРЕДИ ПОСЛЕ ОБРАБОТКИ И УДАЛЕНИЯ");
        system.displayAllQueues();

        System.out.println("\n14. ОТЧЕТ ПО ОБРАБОТКЕ");
        System.out.println(system.getProcessingReport());

        System.out.println("\n15. ОЧИСТКА ВСЕХ ОЧЕРЕДЕЙ");

        system.clearAllQueues();

        system.displayAllQueues();

        System.out.println("\n16. СТАТИСТИКА ПОСЛЕ ОЧИСТКИ");
        System.out.println(system.getQueueStatistics());

        System.out.println("\n17. ИТОГОВЫЙ ОТЧЕТ");
        System.out.println(system.getProcessingReport());

        System.out.println("\n18. ПРОВЕРКА КРИТИЧЕСКИХ ЗАЯВОК ПОСЛЕ ОЧИСТКИ");

        System.out.println("Есть критические заявки: " + system.hasCriticalRequests());

        System.out.println("\n19. ОБРАБОТКА ПУСТОЙ ОЧЕРЕДИ");

        System.out.println("Результат обработки: " + system.processNextRequest());

        System.out.println("Результат peek: " + system.peekNextRequest());

        System.out.println("\n========================================");
        System.out.println(" ПРОВЕРКА ЗАВЕРШЕНА");
        System.out.println("========================================");
    }

}

