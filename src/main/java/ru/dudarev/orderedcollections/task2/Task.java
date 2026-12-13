package ru.dudarev.orderedcollections.task2;

public class Task {

    private final String name;
    private int priority;
    private final int estimatedTime;

    public Task(String name, int priority, int estimatedTime) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название задачи не должно быть пустым");
        }

        validatePriority(priority);

        if (estimatedTime < 0) {
            throw new IllegalArgumentException("Время выполнения не должно быть отрицательным");
        }

        this.name = name;
        this.priority = priority;
        this.estimatedTime = estimatedTime;
    }

    public String getName() {
        return name;
    }

    public int getPriority() {
        return priority;
    }

    public int getEstimatedTime() {
        return estimatedTime;
    }

    public void setPriority(int priority) {
        validatePriority(priority);
        this.priority = priority;
    }

    private void validatePriority(int priority) {
        if (priority < 1 || priority > 5) {
            throw new IllegalArgumentException("Приоритет должен быть от 1 до 5");
        }
    }

    @Override
    public String toString() {
        return String.format(
                "Задача: %s (приоритет: %d, время: %d мин)",
                name,
                priority,
                estimatedTime
        );
    }
}
