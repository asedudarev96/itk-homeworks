package ru.dudarev.queue.task2;

import java.time.LocalDateTime;
import java.util.Objects;

public class ProductionTask implements Comparable<ProductionTask> {

    private final String taskId;
    private final String description;
    private final TaskType type;
    private final TaskPriority priority;
    private final int estimatedDuration;
    private final LocalDateTime createdTime;

    private TaskStatus status;
    private LocalDateTime startTime;
    private LocalDateTime completedTime;
    private String assignedWorker;

    public ProductionTask(
            String taskId,
            String description,
            TaskType type,
            TaskPriority priority,
            int estimatedDuration
    ) {
        this.taskId = Objects.requireNonNull(taskId, "ID задачи не должен быть null");
        this.description = Objects.requireNonNull(description, "Описание не должно быть null");
        this.type = Objects.requireNonNull(type, "Тип задачи не должен быть null");
        this.priority = Objects.requireNonNull(priority, "Приоритет не должен быть null");

        if (taskId.isBlank()) {
            throw new IllegalArgumentException("ID задачи не должен быть пустым");
        }

        if (description.isBlank()) {
            throw new IllegalArgumentException("Описание не должно быть пустым");
        }

        if (estimatedDuration <= 0) {
            throw new IllegalArgumentException("Продолжительность задачи должна быть больше нуля");
        }

        this.estimatedDuration = estimatedDuration;
        this.status = TaskStatus.PENDING;
        this.createdTime = LocalDateTime.now();
    }

    public String getTaskId() {
        return taskId;
    }

    public String getDescription() {
        return description;
    }

    public TaskType getType() {
        return type;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public int getEstimatedDuration() {
        return estimatedDuration;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getCompletedTime() {
        return completedTime;
    }

    public String getAssignedWorker() {
        return assignedWorker;
    }

    public void setStatus(TaskStatus status) {
        this.status = Objects.requireNonNull(status, "Статус не должен быть null");
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = Objects.requireNonNull(startTime, "Время начала не должно быть null");
    }

    public void setCompletedTime(LocalDateTime completedTime) {
        this.completedTime = Objects.requireNonNull(completedTime, "Время завершения не должно быть null");
    }

    public void setAssignedWorker(String worker) {
        this.assignedWorker = Objects.requireNonNull(worker, "Имя работника не должно быть null");
    }

    @Override
    public int compareTo(ProductionTask other) {
        Objects.requireNonNull(other, "Сравниваемая задача не должна быть null");

        int priorityComparison = this.priority.compareTo(other.priority);

        if (priorityComparison != 0) {
            return priorityComparison;
        }

        return this.createdTime.compareTo(other.createdTime);
    }

    @Override
    public String toString() {
        return String.format(
                "Задача #%s: %s [%s, %s, %d мин, статус: %s]",
                taskId,
                description,
                type,
                priority,
                estimatedDuration,
                status
        );
    }
}
