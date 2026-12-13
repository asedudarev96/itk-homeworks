package ru.dudarev.queue.task1;

import java.time.LocalDateTime;
import java.util.Objects;

public class SupportRequest implements Comparable<SupportRequest> {

    private final String id;
    private final String customerName;
    private final RequestType type;
    private final Priority priority;
    private final String description;
    private final LocalDateTime createdTime;

    private LocalDateTime processedTime;

    public SupportRequest(String id, String customerName, RequestType type, Priority priority, String description) {

        this.id = Objects.requireNonNull(id, "ID не должен быть null");
        this.customerName = Objects.requireNonNull(customerName, "Имя клиента не должно быть null");
        this.type = Objects.requireNonNull(type, "Тип заявки не должен быть null");
        this.priority = Objects.requireNonNull(priority, "Приоритет не должен быть null");
        this.description = Objects.requireNonNull(description, "Описание не должно быть null");

        if (id.isBlank()) {
            throw new IllegalArgumentException("ID не должен быть пустым");
        }

        this.createdTime = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public RequestType getType() {
        return type;
    }

    public Priority getPriority() {
        return priority;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public LocalDateTime getProcessedTime() {
        return processedTime;
    }

    public void setProcessedTime(LocalDateTime processedTime) {
        this.processedTime = Objects.requireNonNull(processedTime, "Время обработки не должно быть null");
    }

    @Override
    public int compareTo(SupportRequest other) {

        Objects.requireNonNull(other, "Сравниваемая заявка не должна быть null");

        int priorityComparison = this.priority.compareTo(other.priority);

        if (priorityComparison != 0) {
            return priorityComparison;
        }

        return this.createdTime.compareTo(other.createdTime);
    }

    @Override
    public String toString() {
        return String.format(
                "Заявка #%s: %s [%s] - %s",
                id,
                customerName,
                priority,
                description
        );
    }
}

