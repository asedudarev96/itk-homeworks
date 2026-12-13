package ru.dudarev.orderedcollections.task3;

public class UsageScenario {

    private final String name;
    private final String description;

    private boolean frequentRandomAccess;
    private boolean frequentAddToBeginning;
    private boolean frequentAddToEnd;
    private boolean queueOperationsNeeded;
    private boolean memorySensitive;
    private boolean knownSize;

    public UsageScenario(String name, String description) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название сценария не должно быть пустым");
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Описание сценария не должно быть пустым");
        }

        this.name = name;
        this.description = description;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isFrequentRandomAccess() {
        return frequentRandomAccess;
    }

    public boolean isFrequentAddToBeginning() {
        return frequentAddToBeginning;
    }

    public boolean isFrequentAddToEnd() {
        return frequentAddToEnd;
    }

    public boolean isQueueOperationsNeeded() {
        return queueOperationsNeeded;
    }

    public boolean isMemorySensitive() {
        return memorySensitive;
    }

    public boolean isKnownSize() {
        return knownSize;
    }

    public void setFrequentRandomAccess(boolean frequentRandomAccess) {
        this.frequentRandomAccess = frequentRandomAccess;
    }

    public void setFrequentAddToBeginning(boolean frequentAddToBeginning) {
        this.frequentAddToBeginning = frequentAddToBeginning;
    }

    public void setFrequentAddToEnd(boolean frequentAddToEnd) {
        this.frequentAddToEnd = frequentAddToEnd;
    }

    public void setQueueOperationsNeeded(boolean queueOperationsNeeded) {
        this.queueOperationsNeeded = queueOperationsNeeded;
    }

    public void setMemorySensitive(boolean memorySensitive) {
        this.memorySensitive = memorySensitive;
    }

    public void setKnownSize(boolean knownSize) {
        this.knownSize = knownSize;
    }

    @Override
    public String toString() {
        return "UsageScenario{" +
                "name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", frequentRandomAccess=" + frequentRandomAccess +
                ", frequentAddToBeginning=" + frequentAddToBeginning +
                ", frequentAddToEnd=" + frequentAddToEnd +
                ", queueOperationsNeeded=" + queueOperationsNeeded +
                ", memorySensitive=" + memorySensitive +
                ", knownSize=" + knownSize +
                '}';
    }
}
