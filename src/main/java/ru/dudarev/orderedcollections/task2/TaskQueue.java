package ru.dudarev.orderedcollections.task2;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.ListIterator;

public class TaskQueue {

    private final LinkedList<Task> tasks;

    private int maxExecutionTime;

    public TaskQueue() {
        this(Integer.MAX_VALUE);
    }

    public TaskQueue(int maxExecutionTime) {
        if (maxExecutionTime < 0) {
            throw new IllegalArgumentException("Максимальное время не должно быть отрицательным");
        }

        this.tasks = new LinkedList<>();
        this.maxExecutionTime = maxExecutionTime;
    }

    public TaskQueue(LinkedList<Task> initialTasks) {
        this(initialTasks, Integer.MAX_VALUE);
    }

    public TaskQueue(LinkedList<Task> initialTasks, int maxExecutionTime) {
        if (initialTasks == null) {
            throw new IllegalArgumentException("Список задач не должен быть null");
        }

        if (maxExecutionTime < 0) {
            throw new IllegalArgumentException("Максимальное время не должно быть отрицательным");
        }

        if (initialTasks.contains(null)) {
            throw new IllegalArgumentException("Список не должен содержать null");
        }

        this.tasks = new LinkedList<>(initialTasks);
        this.maxExecutionTime = maxExecutionTime;

        if (calculateTotalTime() > maxExecutionTime) {
            throw new IllegalArgumentException("Суммарное время задач превышает установленное ограничение");
        }
    }

    private long calculateTotalTime() {
        long total = 0;

        for (Task task : tasks) {
            total += task.getEstimatedTime();
        }

        return total;
    }

    private void checkTaskCapacity(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Задача не должна быть null");
        }

        long newTotalTime = calculateTotalTime() + task.getEstimatedTime();

        if (newTotalTime > maxExecutionTime) {
            throw new IllegalStateException("Добавление задачи превысит максимальное время очереди");
        }
    }

    private int findUrgentTaskIndex() {
        ListIterator<Task> iterator = tasks.listIterator();

        int urgentIndex = -1;
        int currentIndex = 0;
        int highestPriority = Integer.MAX_VALUE;

        while (iterator.hasNext()) {
            Task task = iterator.next();

            int priority = task.getPriority();

            if (priority <= 2 && priority < highestPriority) {
                highestPriority = priority;
                urgentIndex = currentIndex;
            }

            currentIndex++;
        }

        return urgentIndex;
    }

    public void addUrgentTask(Task task) {
        checkTaskCapacity(task);

        tasks.addFirst(task);
    }

    public void addRegularTask(Task task) {
        checkTaskCapacity(task);

        tasks.addLast(task);
    }

    public void addTaskAfter(int index, Task task) {
        if (task == null) {throw new IllegalArgumentException("Задача не должна быть null");
        }

        if (index < 0 || index >= tasks.size()) {
            throw new IndexOutOfBoundsException("Некорректный индекс: " + index);
        }

        checkTaskCapacity(task);

        tasks.add(index + 1, task);
    }

    public Task processNextTask() {
        if (tasks.isEmpty()) {
            return null;
        }

        return tasks.removeFirst();
    }

    public Task processUrgentTask() {
        int urgentIndex = findUrgentTaskIndex();

        if (urgentIndex == -1) {
            return null;
        }

        return tasks.remove(urgentIndex);
    }

    public Task processLastTask() {
        if (tasks.isEmpty()) {
            return null;
        }

        return tasks.removeLast();
    }

    public Task peekNextTask() {
        return tasks.peekFirst();
    }

    public Task peekUrgentTask() {
        int urgentIndex = findUrgentTaskIndex();

        if (urgentIndex == -1) {
            return null;
        }

        ListIterator<Task> iterator = tasks.listIterator(urgentIndex);

        return iterator.next();
    }

    public Task peekLastTask() {
        return tasks.peekLast();
    }

    public Task findTaskByName(String taskName) {
        if (taskName == null || taskName.isBlank()) {
            return null;
        }

        for (Task task : tasks) {
            if (task.getName().equals(taskName)) {
                return task;
            }
        }

        return null;
    }

    public LinkedList<Task> getHighPriorityTasks() {
        LinkedList<Task> result = new LinkedList<>();

        for (Task task : tasks) {
            if (task.getPriority() <= 2) {
                result.addLast(task);
            }
        }

        return result;
    }

    public LinkedList<Task> getQuickTasks() {
        LinkedList<Task> result = new LinkedList<>();

        for (Task task : tasks) {
            if (task.getEstimatedTime() < 10) {
                result.addLast(task);
            }
        }

        return result;
    }

    public boolean promoteTask(String taskName) {
        if (taskName == null || taskName.isBlank()) {
            return false;
        }

        ListIterator<Task> iterator = tasks.listIterator();

        while (iterator.hasNext()) {
            Task task = iterator.next();

            if (task.getName().equals(taskName)) {
                iterator.remove();
                tasks.addFirst(task);

                return true;
            }
        }

        return false;
    }

    public boolean removeTask(String taskName) {
        if (taskName == null || taskName.isBlank()) {
            return false;
        }

        ListIterator<Task> iterator = tasks.listIterator();

        while (iterator.hasNext()) {
            Task task = iterator.next();

            if (task.getName().equals(taskName)) {
                iterator.remove();

                return true;
            }
        }

        return false;
    }

    public void clearCompletedTasks() {
        ListIterator<Task> iterator = tasks.listIterator();

        while (iterator.hasNext()) {
            Task task = iterator.next();

            if (task.getPriority() == 5) {
                iterator.remove();
            }
        }
    }

    public int getTotalTasks() {
        return tasks.size();
    }

    public int getTotalTime() {
        return Math.toIntExact(calculateTotalTime());
    }

    public String getQueueStatus() {
        if (tasks.isEmpty()) {
            return "Очередь пуста";
        }

        StringBuilder result = new StringBuilder();

        int index = 1;

        for (Task task : tasks) {
            result.append(index++)
                    .append(". ")
                    .append(task)
                    .append(System.lineSeparator());
        }

        return result.toString();
    }

    public boolean isEmpty() {
        return tasks.isEmpty();
    }

    public void mergeQueue(TaskQueue other) {
        if (other == null) {
            throw new IllegalArgumentException("Очередь не должна быть null");
        }

        if (other == this) {
            throw new IllegalArgumentException("Нельзя объединить очередь саму с собой");
        }

        long newTotalTime = calculateTotalTime() + other.calculateTotalTime();

        if (newTotalTime > maxExecutionTime) {
            throw new IllegalStateException("Объединение превысит максимальное время очереди");
        }

        tasks.addAll(other.tasks);
    }

    public void sortByPriority() {
        tasks.sort(Comparator.comparingInt(Task::getPriority));
    }

    public boolean deferTask(String taskName) {
        if (taskName == null || taskName.isBlank()) {
            return false;
        }

        ListIterator<Task> iterator = tasks.listIterator();

        while (iterator.hasNext()) {
            Task task = iterator.next();

            if (task.getName().equals(taskName)) {
                iterator.remove();
                tasks.addLast(task);

                return true;
            }
        }

        return false;
    }

    public boolean changeTaskPriority(String taskName, int newPriority) {
        if (newPriority < 1 || newPriority > 5) {
            throw new IllegalArgumentException("Приоритет должен быть от 1 до 5");
        }

        Task task = findTaskByName(taskName);

        if (task == null) {
            return false;
        }

        task.setPriority(newPriority);

        return true;
    }

    public int getMaxExecutionTime() {
        return maxExecutionTime;
    }

    public void setMaxExecutionTime(int maxExecutionTime) {
        if (maxExecutionTime < 0) {
            throw new IllegalArgumentException("Максимальное время не должно быть отрицательным");
        }

        if (calculateTotalTime() > maxExecutionTime) {
            throw new IllegalStateException("Новое ограничение меньше текущего времени задач");
        }

        this.maxExecutionTime = maxExecutionTime;
    }

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println(" СИСТЕМА УПРАВЛЕНИЯ ОЧЕРЕДЬЮ ЗАДАЧ");
        System.out.println("========================================");

        System.out.println("\n1. СОЗДАНИЕ ОЧЕРЕДЕЙ");

        TaskQueue queue = new TaskQueue();

        LinkedList<Task> initialTasks = new LinkedList<>();

        initialTasks.add(new Task("Подготовить отчет", 3, 30));

        initialTasks.add(new Task("Проверить почту", 4, 5));

        TaskQueue queueFromCollection = new TaskQueue(initialTasks);

        System.out.println("Пустая очередь: " + queue.isEmpty());

        System.out.println("Очередь из коллекции:");

        System.out.println(queueFromCollection.getQueueStatus());

        System.out.println("\n2. ДОБАВЛЕНИЕ ЗАДАЧ");

        Task task1 = new Task("Разработать API", 2, 60);
        Task task2 = new Task("Исправить ошибку", 1, 20);
        Task task3 = new Task("Написать тесты", 3, 40);
        Task task4 = new Task("Обновить документацию", 4, 15);
        Task task5 = new Task("Проверить логи", 5, 5);

        queue.addRegularTask(task1);
        queue.addRegularTask(task3);

        System.out.println("Добавлены обычные задачи");

        queue.addUrgentTask(task2);

        System.out.println("Добавлена срочная задача");

        queue.addTaskAfter(1, task4);

        System.out.println("Задача добавлена после индекса 1");

        queue.addRegularTask(task5);

        System.out.println("Добавлена последняя задача");

        System.out.println("\nТекущая очередь:");

        System.out.println(queue.getQueueStatus());

        System.out.println("\n3. ПРОСМОТР ЗАДАЧ");

        System.out.println("Следующая задача: " + queue.peekNextTask());

        System.out.println("Срочная задача: " + queue.peekUrgentTask());

        System.out.println("Последняя задача: " + queue.peekLastTask());

        System.out.println("Количество задач: " + queue.getTotalTasks());

        System.out.println("\n4. ПОИСК И ФИЛЬТРАЦИЯ");

        System.out.println("Поиск задачи: " + queue.findTaskByName("Написать тесты"));

        System.out.println("Поиск отсутствующей задачи: " + queue.findTaskByName("Удалить базу"));

        System.out.println("\nЗадачи с высоким приоритетом:");

        for (Task task : queue.getHighPriorityTasks()) {
            System.out.println(task);
        }

        System.out.println("\nБыстрые задачи:");

        for (Task task : queue.getQuickTasks()) {
            System.out.println(task);
        }

        System.out.println("\n5. УПРАВЛЕНИЕ ОЧЕРЕДЬЮ");

        System.out.println("Перемещение в начало: " + queue.promoteTask("Обновить документацию"));

        System.out.println("\nОчередь после перемещения:");

        System.out.println(queue.getQueueStatus());

        System.out.println("Удаление задачи: " + queue.removeTask("Написать тесты"));

        System.out.println("Удаление отсутствующей задачи: " + queue.removeTask("Удалить базу"));

        System.out.println("\nОчередь до очистки:");

        System.out.println(queue.getQueueStatus());

        queue.clearCompletedTasks();

        System.out.println("Очередь после удаления приоритета 5:");

        System.out.println(queue.getQueueStatus());

        System.out.println("\n6. ОБРАБОТКА ЗАДАЧ");

        System.out.println("FIFO: " + queue.processNextTask());

        System.out.println("Срочная обработка: " + queue.processUrgentTask());

        System.out.println("LIFO: " + queue.processLastTask());

        System.out.println("\nОчередь после обработки:");

        System.out.println(queue.getQueueStatus());

        System.out.println("\n7. СТАТИСТИКА");

        System.out.println("Количество задач: " + queue.getTotalTasks());

        System.out.println("Общее время: " + queue.getTotalTime() + " мин");

        System.out.println("Очередь пуста: " + queue.isEmpty());

        System.out.println("\n8. ОБЪЕДИНЕНИЕ ОЧЕРЕДЕЙ");

        TaskQueue firstQueue = new TaskQueue();
        firstQueue.addRegularTask(new Task("Задача A", 2, 15));
        firstQueue.addRegularTask(new Task("Задача B", 3, 20));

        TaskQueue secondQueue = new TaskQueue();
        secondQueue.addRegularTask(new Task("Задача C", 1, 10));
        secondQueue.addRegularTask(new Task("Задача D", 4, 25));

        firstQueue.mergeQueue(secondQueue);

        System.out.println("Объединенная очередь:");

        System.out.println(firstQueue.getQueueStatus());

        System.out.println("Вторая очередь после объединения:");

        System.out.println(secondQueue.getQueueStatus());

        System.out.println("\n9. СОРТИРОВКА ПО ПРИОРИТЕТУ");

        firstQueue.sortByPriority();

        System.out.println(firstQueue.getQueueStatus());

        System.out.println("\n10. ОТЛОЖЕННЫЕ ЗАДАЧИ");

        System.out.println("Перемещение задачи в конец: " + firstQueue.deferTask("Задача A"));

        System.out.println(firstQueue.getQueueStatus());

        System.out.println("\n11. ИЗМЕНЕНИЕ ПРИОРИТЕТА");

        System.out.println("Изменение приоритета задачи B: " + firstQueue.changeTaskPriority("Задача B", 1));

        System.out.println("Очередь до повторной сортировки:");

        System.out.println(firstQueue.getQueueStatus());

        firstQueue.sortByPriority();

        System.out.println("Очередь после повторной сортировки:");

        System.out.println(firstQueue.getQueueStatus());

        System.out.println("\n12. ОГРАНИЧЕНИЕ ВРЕМЕНИ");

        TaskQueue limitedQueue = new TaskQueue(30);

        limitedQueue.addRegularTask(new Task("Задача 1", 1, 10));

        limitedQueue.addRegularTask(new Task("Задача 2", 2, 15));

        System.out.println("Максимальное время: " + limitedQueue.getMaxExecutionTime() + " мин");

        System.out.println("Текущее время: " + limitedQueue.getTotalTime() + " мин");

        try {
            limitedQueue.addRegularTask(new Task("Задача 3", 3, 10)
            );
        } catch (IllegalStateException exception) {
            System.out.println("Ограничение сработало: " + exception.getMessage());
        }

        System.out.println("\nОчередь после попытки добавления:");

        System.out.println(limitedQueue.getQueueStatus());

        System.out.println("\n13. ПРОВЕРКА ГРАНИЧНЫХ СЛУЧАЕВ");

        System.out.println("Обработка пустой очереди: " + queue.processNextTask());

        System.out.println("Обработка срочной задачи при отсутствии срочных: " + queue.processUrgentTask());

        System.out.println("Поиск отсутствующей задачи: " + queue.findTaskByName("Несуществующая"));

        System.out.println("Удаление отсутствующей задачи: " + queue.removeTask("Несуществующая"));

        System.out.println("Отложить отсутствующую задачу: " + queue.deferTask("Несуществующая"));

        try {
            queue.addTaskAfter(100, new Task("Неверная задача", 1, 5));
        } catch (IndexOutOfBoundsException exception) {
            System.out.println("Обработка неверного индекса: " + exception.getClass().getSimpleName());
        }

        try {
            new Task("Неправильный приоритет", 6, 10);
        } catch (IllegalArgumentException exception) {
            System.out.println("Обработка неверного приоритета: " + exception.getMessage());
        }

        try {
            firstQueue.mergeQueue(firstQueue);
        } catch (IllegalArgumentException exception) {
            System.out.println("Обработка объединения очереди с самой собой: " + exception.getMessage());
        }


        System.out.println("\n14. ОЧИСТКА ОЧЕРЕДЕЙ");

        while (!firstQueue.isEmpty()) {
            System.out.println("Обработана задача: " + firstQueue.processNextTask());
        }

        System.out.println(
                "Первая очередь пуста: " + firstQueue.isEmpty()
        );

        System.out.println("\n========================================");
        System.out.println(" ПРОВЕРКА ЗАВЕРШЕНА");
        System.out.println("========================================");
    }
}
