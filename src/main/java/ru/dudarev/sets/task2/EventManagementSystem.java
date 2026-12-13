package ru.dudarev.sets.task2;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NavigableSet;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Supplier;

enum EventType {
    INFO,
    WARNING,
    ERROR,
    SECURITY,
    PERFORMANCE
}

final class Event implements Comparable<Event> {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private final String id;
    private final EventType type;
    private final String message;
    private final LocalDateTime timestamp;
    private final int priority;
    private final String category;

    public Event(String id, EventType type, String message, int priority) {
        this(id, type, message, priority, "GENERAL", LocalDateTime.now());
    }

    public Event(String id, EventType type, String message, int priority, String category) {
        this(id, type, message, priority, category, LocalDateTime.now());
    }

    public Event(String id, EventType type, String message, int priority, String category, LocalDateTime timestamp) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID не может быть пустым");
        }

        if (type == null) {
            throw new IllegalArgumentException("Тип события не может быть null");
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Сообщение не может быть пустым");
        }

        if (priority < 1 || priority > 5) {
            throw new IllegalArgumentException("Приоритет должен быть от 1 до 5");
        }

        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Категория не может быть пустой");
        }

        if (timestamp == null) {
            throw new IllegalArgumentException("Время не может быть null");
        }

        this.id = id;
        this.type = type;
        this.message = message;
        this.priority = priority;
        this.category = category;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public EventType getType() {
        return type;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public int getPriority() {
        return priority;
    }

    public String getCategory() {
        return category;
    }

    @Override
    public int compareTo(Event other) {

        int result = Integer.compare(this.priority, other.priority);

        if (result != 0) {
            return result;
        }

        result = this.timestamp.compareTo(other.timestamp);

        if (result != 0) {
            return result;
        }

        result = this.id.compareTo(other.id);

        if (result != 0) {
            return result;
        }

        result = this.type.compareTo(other.type);

        if (result != 0) {
            return result;
        }

        result = this.message.compareTo(other.message);

        if (result != 0) {
            return result;
        }

        return this.category.compareTo(other.category);
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Event)) {
            return false;
        }

        Event other = (Event) obj;

        return priority == other.priority
                && id.equals(other.id)
                && type == other.type
                && message.equals(other.message)
                && timestamp.equals(other.timestamp)
                && category.equals(other.category);
    }

    @Override
    public int hashCode() {

        return Objects.hash(id, type, message, timestamp, priority, category);
    }

    @Override
    public String toString() {

        return String.format(
                "[%s] %s: %s (приоритет: %d, категория: %s, время: %s)",
                id,
                type,
                message,
                priority,
                category,
                timestamp.format(FORMATTER)
        );
    }
}

public class EventManagementSystem {

    private final Set<Event> allEvents;

    private final LinkedHashSet<Event> orderedEvents;

    private final NavigableSet<Event> prioritizedEvents;

    private final Map<String, Event> eventsById;

    private final List<String> notifications;

    private static volatile long performanceSink;

    public EventManagementSystem() {

        allEvents = new HashSet<>();

        orderedEvents = new LinkedHashSet<>();

        prioritizedEvents = new TreeSet<>();

        eventsById = new HashMap<>();

        notifications = new ArrayList<>();
    }

    public boolean addEvent(Event event) {

        if (event == null) {
            return false;
        }

        if (eventsById.containsKey(event.getId())) {
            return false;
        }

        allEvents.add(event);

        orderedEvents.add(event);

        prioritizedEvents.add(event);

        eventsById.put(event.getId(), event);

        if (event.getPriority() <= 2) {

            notifications.add("Важное событие: " + event.getMessage() + " (приоритет: " + event.getPriority() + ")");
        }

        return true;
    }

    public int addEvents(Collection<Event> events) {

        if (events == null) {
            return 0;
        }

        int added = 0;

        for (Event event : events) {

            if (addEvent(event)) {
                added++;
            }
        }

        return added;
    }

    public Set<Event> getAllEvents() {

        return new HashSet<>(allEvents);
    }

    public List<Event> getEventsInOrder() {

        return new ArrayList<>(orderedEvents);
    }

    public List<Event> getEventsByPriority() {

        return new ArrayList<>(prioritizedEvents);
    }

    public Set<Event> getEventsByType(EventType type) {

        Set<Event> result = new HashSet<>();

        if (type == null) {
            return result;
        }

        for (Event event : allEvents) {

            if (event.getType() == type) {
                result.add(event);
            }
        }

        return result;
    }

    public Set<Event> getHighPriorityEvents() {

        Set<Event> result = new TreeSet<>();

        for (Event event : prioritizedEvents) {

            if (event.getPriority() > 2) {
                break;
            }

            result.add(event);
        }

        return result;
    }

    public List<Event> getRecentEvents(int count) {

        if (count <= 0) {
            return new ArrayList<>();
        }

        List<Event> events = new ArrayList<>(orderedEvents);

        int start = Math.max(0, events.size() - count);

        return new ArrayList<>(events.subList(start, events.size()));
    }

    public Set<Event> searchByMessage(String pattern) {

        Set<Event> result = new HashSet<>();

        if (pattern == null || pattern.isBlank()) {
            return result;
        }

        String normalizedPattern = normalizeMessage(pattern);

        for (Event event : allEvents) {

            String normalizedMessage = normalizeMessage(event.getMessage());

            if (normalizedMessage.contains(normalizedPattern)) {
                result.add(event);
            }
        }

        return result;
    }

    public Set<Event> getEventsByCategory(String category) {

        Set<Event> result = new HashSet<>();

        if (category == null || category.isBlank()) {
            return result;
        }

        for (Event event : allEvents) {

            if (event.getCategory().equalsIgnoreCase(category.trim())) {
                result.add(event);
            }
        }

        return result;
    }

    private String normalizeMessage(String message) {

        return message.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
    }

    public Set<Event> getEventsFromLastHour() {

        LocalDateTime now = LocalDateTime.now();

        return getEventsInTimeRange(now.minusHours(1), now);
    }

    public Set<Event> getEventsInTimeRange(LocalDateTime start, LocalDateTime end) {

        Set<Event> result = new HashSet<>();

        if (start == null || end == null || start.isAfter(end)) {
            return result;
        }

        for (Event event : allEvents) {

            LocalDateTime timestamp = event.getTimestamp();

            if (!timestamp.isBefore(start) && !timestamp.isAfter(end)) {

                result.add(event);
            }
        }

        return result;
    }

    public String getEventStatistics() {

        StringBuilder result = new StringBuilder();

        result.append("Всего событий: ").append(allEvents.size()).append("\n\n");

        result.append("Распределение по типам:\n");

        for (EventType type : EventType.values()) {

            result.append(type).append(": ").append(getEventsByType(type).size()).append("\n");
        }

        result.append("\nРаспределение по приоритетам:\n");

        Map<Integer, Integer> distribution = getPriorityDistribution();

        for (int priority = 1; priority <= 5; priority++) {

            result.append(priority).append(": ").append(distribution.get(priority)).append("\n");
        }

        return result.toString();
    }

    public EventType getMostFrequentEventType() {

        if (allEvents.isEmpty()) {
            return null;
        }

        EventType mostFrequent = null;

        int maxCount = 0;

        for (EventType type : EventType.values()) {

            int count = getEventsByType(type).size();

            if (count > maxCount) {
                maxCount = count;
                mostFrequent = type;
            }
        }

        return mostFrequent;
    }

    public Map<Integer, Integer> getPriorityDistribution() {

        Map<Integer, Integer> result = new TreeMap<>();

        for (int priority = 1; priority <= 5; priority++) {
            result.put(priority, 0);
        }

        for (Event event : allEvents) {

            int priority = event.getPriority();

            result.put(priority, result.get(priority) + 1);
        }

        return result;
    }

    public boolean removeEvent(String id) {

        if (id == null || id.isBlank()) {
            return false;
        }

        Event event = eventsById.remove(id);

        if (event == null) {
            return false;
        }

        allEvents.remove(event);

        orderedEvents.remove(event);

        prioritizedEvents.remove(event);

        return true;
    }

    public int removeOldEvents(LocalDateTime threshold) {

        if (threshold == null) {
            return 0;
        }

        List<Event> toRemove = new ArrayList<>();

        for (Event event : allEvents) {

            if (event.getTimestamp().isBefore(threshold)) {
                toRemove.add(event);
            }
        }

        for (Event event : toRemove) {
            removeEvent(event.getId());
        }

        return toRemove.size();
    }

    public int removeEventsByType(EventType type) {

        if (type == null) {
            return 0;
        }

        List<Event> toRemove = new ArrayList<>();

        for (Event event : allEvents) {

            if (event.getType() == type) {
                toRemove.add(event);
            }
        }

        for (Event event : toRemove) {
            removeEvent(event.getId());
        }

        return toRemove.size();
    }

    public void clearAllEvents() {

        allEvents.clear();

        orderedEvents.clear();

        prioritizedEvents.clear();

        eventsById.clear();

        notifications.clear();
    }

    public boolean isSystemConsistent() {

        if (allEvents.size() != orderedEvents.size()
                || allEvents.size() != prioritizedEvents.size()
                || allEvents.size() != eventsById.size()) {

            return false;
        }

        for (Event event : allEvents) {

            if (!orderedEvents.contains(event)
                    || !prioritizedEvents.contains(event)
                    || !eventsById.containsKey(event.getId())
                    || !event.equals(eventsById.get(event.getId()))) {

                return false;
            }
        }

        return true;
    }

    public void comparePerformance() {

        System.out.println("\n=== Сравнение производительности ===");

        int size = 10_000;

        int repetitions = 3;

        List<Event> testEvents = new ArrayList<>();

        LocalDateTime baseTime = LocalDateTime.now();

        for (int i = 0; i < size; i++) {

            testEvents.add(
                    new Event(
                            "TEST-" + i,
                            EventType.values()[i % EventType.values().length],
                            "Тестовое событие " + i,
                            i % 5 + 1,
                            "TEST",
                            baseTime.plusNanos(i)
                    )
            );
        }

        System.out.println("Количество событий: " + size);
        System.out.println("Количество измерений: " + repetitions);

        measurePerformance("HashSet", HashSet::new, testEvents, repetitions);

        measurePerformance("LinkedHashSet", LinkedHashSet::new, testEvents, repetitions);

        measurePerformance("TreeSet", TreeSet::new, testEvents, repetitions);

        System.out.println("\nПримечание: результаты ориентировочные, " + "не являются полноценным JVM-бенчмарком.");
    }

    private void measurePerformance(String name, Supplier<Set<Event>> setFactory, List<Event> events, int repetitions) {

        long totalAddTime = 0;

        long totalSearchTime = 0;

        long totalRemoveTime = 0;

        runPerformanceRound(setFactory, events);

        for (int i = 0; i < repetitions; i++) {

            Set<Event> set = setFactory.get();

            long start = System.nanoTime();

            for (Event event : events) {
                set.add(event);
            }

            totalAddTime += System.nanoTime() - start;

            start = System.nanoTime();

            long found = 0;

            for (Event event : events) {

                if (set.contains(event)) {
                    found++;
                }
            }

            totalSearchTime += System.nanoTime() - start;

            performanceSink += found;

            start = System.nanoTime();

            for (Event event : events) {
                set.remove(event);
            }

            totalRemoveTime += System.nanoTime() - start;

            performanceSink += set.size();
        }

        System.out.println("\n" + name);

        System.out.printf(Locale.ROOT, "Добавление: %.3f мс%n", totalAddTime / repetitions / 1_000_000.0);

        System.out.printf(Locale.ROOT, "Поиск: %.3f мс%n", totalSearchTime / repetitions / 1_000_000.0);

        System.out.printf(Locale.ROOT, "Удаление: %.3f мс%n", totalRemoveTime / repetitions / 1_000_000.0);
    }

    private void runPerformanceRound(Supplier<Set<Event>> setFactory, List<Event> events) {

        Set<Event> set = setFactory.get();

        set.addAll(events);

        for (Event event : events) {
            performanceSink += set.contains(event) ? 1 : 0;
        }

        set.removeAll(events);
    }

    public Set<EventType> getEventTypesInOrder() {

        Set<EventType> result = new LinkedHashSet<>();

        for (Event event : orderedEvents) {
            result.add(event.getType());
        }

        return result;
    }

    public Set<Event> getEventsSortedByType() {

        Comparator<Event> comparator =
                Comparator.comparing(Event::getType)
                        .thenComparing(Event::getTimestamp)
                        .thenComparing(Event::getId)
                        .thenComparingInt(Event::getPriority)
                        .thenComparing(Event::getMessage)
                        .thenComparing(Event::getCategory);

        Set<Event> result = new TreeSet<>(comparator);

        result.addAll(allEvents);

        return result;
    }

    public Set<Event> findDuplicateEvents() {

        Set<Event> result = new HashSet<>();

        Map<DuplicateKey, Event> seen = new HashMap<>();

        for (Event event : allEvents) {

            DuplicateKey key = new DuplicateKey(event.getType(), normalizeMessage(event.getMessage()));

            Event previous = seen.putIfAbsent(key, event);

            if (previous != null) {

                result.add(previous);

                result.add(event);
            }
        }

        return result;
    }

    private record DuplicateKey(
            EventType type,
            String message
    ) {
    }

    public List<String> getNotifications() {

        return new ArrayList<>(notifications);
    }

    public void clearNotifications() {

        notifications.clear();
    }

    public String exportToCsv() {

        StringBuilder result = new StringBuilder();

        result.append("id,type,message,priority,category,timestamp\n");

        for (Event event : orderedEvents) {

            result.append(escapeCsv(event.getId())).append(",");

            result.append(escapeCsv(event.getType().name())).append(",");

            result.append(escapeCsv(event.getMessage())).append(",");

            result.append(event.getPriority()).append(",");

            result.append(escapeCsv(event.getCategory())).append(",");

            result.append(escapeCsv(event.getTimestamp().toString()));

            result.append("\n");
        }

        return result.toString();
    }

    private String escapeCsv(String value) {

        return "\""
                + value.replace("\"", "\"\"")
                + "\"";
    }

    public String exportToJson() {

        StringBuilder result = new StringBuilder();

        result.append("[\n");

        int index = 0;

        for (Event event : orderedEvents) {

            result.append("  {");

            result.append("\"id\":\"").append(escapeJson(event.getId())).append("\",");

            result.append("\"type\":\"").append(event.getType()).append("\",");

            result.append("\"message\":\"").append(escapeJson(event.getMessage())).append("\",");

            result.append("\"priority\":").append(event.getPriority()).append(",");

            result.append("\"category\":\"").append(escapeJson(event.getCategory())).append("\",");

            result.append("\"timestamp\":\"").append(event.getTimestamp()).append("\"");

            result.append("}");

            if (++index < orderedEvents.size()) {
                result.append(",");
            }

            result.append("\n");
        }

        result.append("]");

        return result.toString();
    }

    private String escapeJson(String value) {

        StringBuilder result = new StringBuilder();

        for (char character : value.toCharArray()) {

            switch (character) {

                case '"' -> result.append("\\\"");
                case '\\' -> result.append("\\\\");
                case '\b' -> result.append("\\b");
                case '\f' -> result.append("\\f");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '\t' -> result.append("\\t");

                default -> {

                    if (character < 0x20) {

                        result.append(
                                String.format(
                                        "\\u%04x",
                                        (int) character
                                )
                        );

                    } else {
                        result.append(character);
                    }
                }
            }
        }

        return result.toString();
    }

    public Map<Integer, Integer> getHourlyEventTrends() {

        Map<Integer, Integer> result = new TreeMap<>();

        for (int hour = 0; hour < 24; hour++) {
            result.put(hour, 0);
        }

        for (Event event : allEvents) {

            int hour = event.getTimestamp().getHour();

            result.put(hour, result.get(hour) + 1);
        }

        return result;
    }

    public Map<LocalDate, Integer> getDailyEventTrends() {

        Map<LocalDate, Integer> result = new TreeMap<>();

        for (Event event : allEvents) {

            LocalDate date = event.getTimestamp().toLocalDate();

            result.merge(date, 1, Integer::sum);
        }

        return result;
    }

    public static void main(String[] args) {

        EventManagementSystem system = new EventManagementSystem();

        LocalDateTime now = LocalDateTime.now();

        System.out.println("=== 1. Добавление событий ===");

        Event e1 = new Event(
                "001",
                EventType.INFO,
                "Система запущена",
                3,
                "SYSTEM",
                now.minusMinutes(50)
        );

        Event e2 = new Event(
                "002",
                EventType.WARNING,
                "Высокая загрузка CPU",
                2,
                "SERVER",
                now.minusMinutes(40)
        );

        Event e3 = new Event(
                "003",
                EventType.ERROR,
                "Ошибка базы данных",
                1,
                "DATABASE",
                now.minusMinutes(30)
        );

        Event e4 = new Event(
                "004",
                EventType.SECURITY,
                "Попытка несанкционированного доступа",
                1,
                "SECURITY",
                now.minusMinutes(20)
        );

        Event e5 = new Event(
                "005",
                EventType.INFO,
                "Резервное копирование завершено",
                4,
                "BACKUP",
                now.minusMinutes(10)
        );

        Event e6 = new Event(
                "006",
                EventType.ERROR,
                "Ошибка базы данных",
                2,
                "DATABASE",
                now.minusMinutes(5)
        );

        Event e7 = new Event(
                "007",
                EventType.WARNING,
                "Старое предупреждение",
                3,
                "SERVER",
                now.minusDays(2)
        );

        Event e8 = new Event(
                "008",
                EventType.INFO,
                "Проверка упрощенного конструктора",
                3
        );

        Event e9 = new Event(
                "009",
                EventType.WARNING,
                "Проверка конструктора с категорией",
                4,
                "MAINTENANCE"
        );

        System.out.println("Добавление 001: " + system.addEvent(e1));
        System.out.println("Добавление 002: " + system.addEvent(e2));
        System.out.println("Добавление 003: " + system.addEvent(e3));
        System.out.println("Добавление 004: " + system.addEvent(e4));
        System.out.println("Добавление 005: " + system.addEvent(e5));

        System.out.println("Массовое добавление: " + system.addEvents(Arrays.asList(e6, e7, e1, null)));

        System.out.println("Добавление 008: " + system.addEvent(e8));

        System.out.println("Добавление 009: " + system.addEvent(e9));

        System.out.println("Повторное добавление ID 001: " + system.addEvent(e1));

        System.out.println("Добавление null: " + system.addEvent(null));

        System.out.println("Целостность системы: " + system.isSystemConsistent());

        System.out.println("\n=== 2. Все события ===");

        system.getAllEvents().forEach(System.out::println);

        System.out.println("\n=== В порядке добавления ===");

        system.getEventsInOrder().forEach(System.out::println);

        System.out.println("\n=== По приоритету ===");

        system.getEventsByPriority().forEach(System.out::println);

        System.out.println("\n=== 3. Фильтрация и поиск ===");

        System.out.println("\nСобытия ERROR:");

        system.getEventsByType(EventType.ERROR).forEach(System.out::println);

        System.out.println("\nСобытия с высоким приоритетом:");

        system.getHighPriorityEvents().forEach(System.out::println);

        System.out.println("\nПоследние 3 добавленных события:");

        system.getRecentEvents(3).forEach(System.out::println);

        System.out.println("\nПоиск по сообщению CPU:");

        system.searchByMessage("CPU").forEach(System.out::println);

        System.out.println("\nПоиск по категории DATABASE:");

        system.getEventsByCategory("DATABASE").forEach(System.out::println);

        System.out.println("\n=== 4. Временные диапазоны ===");

        System.out.println("\nСобытия за последний час:");

        system.getEventsFromLastHour().forEach(System.out::println);

        System.out.println("\nСобытия за последние 15 минут:");

        system.getEventsInTimeRange(now.minusMinutes(15), now).forEach(System.out::println);

        System.out.println("\nНекорректный диапазон:");

        System.out.println(system.getEventsInTimeRange(now, now.minusDays(1)).size());

        System.out.println("\n=== 5. Статистика ===");

        System.out.println(system.getEventStatistics());

        System.out.println("Самый частый тип: " + system.getMostFrequentEventType());

        System.out.println("Распределение по приоритетам: " + system.getPriorityDistribution());

        System.out.println("\n=== 6. Специализированные выборки ===");

        System.out.println("Типы в порядке первого появления:");

        System.out.println(system.getEventTypesInOrder());

        System.out.println("\nСобытия, отсортированные по типу:");

        system.getEventsSortedByType().forEach(System.out::println);

        System.out.println("\nПовторяющиеся события:");

        system.findDuplicateEvents().forEach(System.out::println);

        System.out.println("\n=== 7. Оповещения ===");

        system.getNotifications().forEach(System.out::println);

        System.out.println("\n=== 8. Экспорт CSV ===");

        System.out.println(system.exportToCsv());

        System.out.println("\n=== 9. Экспорт JSON ===");

        System.out.println(system.exportToJson());

        System.out.println("\n=== 10. Анализ тенденций ===");

        System.out.println("По часам:");

        System.out.println(system.getHourlyEventTrends());

        System.out.println("\nПо дням:");

        System.out.println(system.getDailyEventTrends());

        System.out.println("\n=== 11. Удаление старых событий ===");

        System.out.println("Удалено: " + system.removeOldEvents(now.minusDays(1)));

        System.out.println("Осталось событий: " + system.getAllEvents().size());

        System.out.println("Целостность: " + system.isSystemConsistent());

        System.out.println("\n=== 12. Удаление по типу ===");

        System.out.println("Удалено ERROR: " + system.removeEventsByType(EventType.ERROR));

        System.out.println("Целостность: " + system.isSystemConsistent());

        System.out.println("\n=== 13. Удаление по ID ===");

        System.out.println("Удаление 002: " + system.removeEvent("002"));

        System.out.println("Повторное удаление 002: " + system.removeEvent("002"));

        System.out.println("Целостность: " + system.isSystemConsistent());

        System.out.println("\n=== 14. Сравнение производительности ===");

        system.comparePerformance();

        System.out.println("\n=== 15. Проверка граничных случаев ===");

        System.out.println("Поиск с пустым шаблоном: " + system.searchByMessage("").size());

        System.out.println("Поиск с null: " + system.searchByMessage(null).size());

        System.out.println("Последние 0 событий: " + system.getRecentEvents(0).size());

        System.out.println("Последние -5 событий: " + system.getRecentEvents(-5).size());

        System.out.println("Удаление с null: " + system.removeEvent(null));

        System.out.println("Удаление старых событий с null: " + system.removeOldEvents(null));

        System.out.println("Удаление событий с null типом: " + system.removeEventsByType(null));

        System.out.println("Поиск с null категорией: " + system.getEventsByCategory(null).size());

        System.out.println("\n=== 16. Очистка уведомлений ===");

        system.clearNotifications();

        System.out.println("Уведомления очищены: " + system.getNotifications().isEmpty());

        System.out.println("\n=== 17. Полная очистка ===");

        system.clearAllEvents();

        System.out.println("Все события удалены: " + system.getAllEvents().isEmpty());

        System.out.println("Журнал пуст: " + system.getEventsInOrder().isEmpty());

        System.out.println("Приоритетное множество пусто: " + system.getEventsByPriority().isEmpty());

        System.out.println("Индекс ID пуст: " + system.eventsById.isEmpty());

        System.out.println("Целостность после очистки: " + system.isSystemConsistent());
    }
}

