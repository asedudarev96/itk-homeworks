package ru.dudarev.orderedcollections.task3;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;

public class ListAnalyzer {

    private static final int ARRAY_LIST_RANDOM_ACCESS_POINTS = 5;
    private static final int ARRAY_LIST_ADD_TO_END_POINTS = 3;
    private static final int ARRAY_LIST_MEMORY_POINTS = 4;
    private static final int ARRAY_LIST_KNOWN_SIZE_POINTS = 2;

    private static final int LINKED_LIST_ADD_TO_BEGINNING_POINTS = 5;
    private static final int LINKED_LIST_ADD_TO_END_POINTS = 1;
    private static final int LINKED_LIST_QUEUE_POINTS = 3;

    public String recommendImplementation(UsageScenario scenario) {

        validateScenario(scenario);

        int arrayListScore = calculateArrayListScore(scenario);
        int linkedListScore = calculateLinkedListScore(scenario);

        if (arrayListScore > linkedListScore) {
            return "ArrayList";
        }

        if (linkedListScore > arrayListScore) {
            return "LinkedList";
        }

        return "Любая реализация";
    }

    private int calculateArrayListScore(UsageScenario scenario) {

        int score = 0;

        if (scenario.isFrequentRandomAccess()) {
            score += ARRAY_LIST_RANDOM_ACCESS_POINTS;
        }

        if (scenario.isFrequentAddToEnd()) {
            score += ARRAY_LIST_ADD_TO_END_POINTS;
        }

        if (scenario.isMemorySensitive()) {
            score += ARRAY_LIST_MEMORY_POINTS;
        }

        if (scenario.isKnownSize()) {
            score += ARRAY_LIST_KNOWN_SIZE_POINTS;
        }

        return score;
    }

    private int calculateLinkedListScore(UsageScenario scenario) {

        int score = 0;

        if (scenario.isFrequentAddToBeginning()) {
            score += LINKED_LIST_ADD_TO_BEGINNING_POINTS;
        }

        if (scenario.isFrequentAddToEnd()) {
            score += LINKED_LIST_ADD_TO_END_POINTS;
        }

        if (scenario.isQueueOperationsNeeded()) {
            score += LINKED_LIST_QUEUE_POINTS;
        }

        return score;
    }

    public String getRecommendationReason(UsageScenario scenario) {

        validateScenario(scenario);

        int arrayListScore = calculateArrayListScore(scenario);
        int linkedListScore = calculateLinkedListScore(scenario);

        String recommendation = recommendImplementation(scenario);

        StringBuilder reason = new StringBuilder();

        reason.append("\n========================================");
        reason.append("\nАНАЛИЗ СЦЕНАРИЯ");
        reason.append("\n========================================");

        reason.append("\nНазвание: ").append(scenario.getName());

        reason.append("\nОписание: ").append(scenario.getDescription());

        reason.append("\n\nХарактеристики:");

        reason.append("\n- Частый доступ по индексу: ").append(scenario.isFrequentRandomAccess());

        reason.append("\n- Частое добавление в начало: ").append(scenario.isFrequentAddToBeginning());

        reason.append("\n- Частое добавление в конец: ").append(scenario.isFrequentAddToEnd());

        reason.append("\n- Необходимы операции очереди: ").append(scenario.isQueueOperationsNeeded());

        reason.append("\n- Важна экономия памяти: ").append(scenario.isMemorySensitive());

        reason.append("\n- Размер заранее известен: ").append(scenario.isKnownSize());

        reason.append("\n\nОценка ArrayList: ").append(arrayListScore).append(" баллов");

        reason.append("\nОценка LinkedList: ").append(linkedListScore).append(" баллов");

        reason.append("\n\nРекомендация: ").append(recommendation);

        reason.append("\n\nОбоснование:");

        if (arrayListScore > linkedListScore) {

            reason.append(
                    "\nArrayList получил более высокую оценку. "
                            + "Он обеспечивает быстрый доступ по индексу O(1), "
                            + "эффективное добавление элементов в конец "
                            + "в среднем O(1) и обычно требует меньше памяти."
            );

        } else if (linkedListScore > arrayListScore) {

            reason.append(
                    "\nLinkedList получил более высокую оценку. "
                            + "Он эффективно добавляет элементы в начало и конец, "
                            + "а также подходит для операций очереди."
            );

        } else {

            reason.append(
                    "\nОбе реализации получили одинаковую оценку. "
                            + "Однозначного преимущества нет. "
                            + "Можно использовать любую реализацию. "
                            + "При отсутствии дополнительных требований "
                            + "обычно предпочтительнее ArrayList благодаря "
                            + "меньшему расходу памяти."
            );
        }

        if (scenario.isFrequentRandomAccess()) {

            reason.append(
                    "\nДополнительно: доступ по индексу в ArrayList "
                            + "выполняется за O(1), а в LinkedList — за O(n)."
            );
        }

        if (scenario.isFrequentAddToBeginning()) {

            reason.append(
                    "\nДополнительно: добавление в начало LinkedList "
                            + "выполняется за O(1), а ArrayList должен "
                            + "сдвинуть существующие элементы за O(n)."
            );
        }

        if (scenario.isFrequentAddToEnd()) {

            reason.append(
                    "\nДополнительно: добавление в конец ArrayList "
                            + "в среднем выполняется за O(1). "
                            + "В LinkedList эта операция выполняется за O(1)."
            );
        }

        if (scenario.isQueueOperationsNeeded()) {

            reason.append(
                    "\nДополнительно: LinkedList позволяет добавлять "
                            + "элементы в конец и удалять из начала за O(1). "
                            + "При удалении первого элемента ArrayList "
                            + "сдвигает остальные элементы за O(n)."
            );
        }

        if (scenario.isMemorySensitive()) {

            reason.append(
                    "\nДополнительно: ArrayList обычно расходует меньше "
                            + "памяти, поскольку хранит элементы в массиве. "
                            + "LinkedList дополнительно хранит ссылки "
                            + "на предыдущий и следующий узлы."
            );
        }

        return reason.toString();
    }

    public List<Object> createRecommendedList(UsageScenario scenario) {

        validateScenario(scenario);

        String recommendation = recommendImplementation(scenario);

        if (recommendation.equals("LinkedList")) {
            return new LinkedList<>();
        }

        return new ArrayList<>();
    }

    public List<Object> createOptimizedList(UsageScenario scenario, int estimatedSize) {

        validateScenario(scenario);

        if (estimatedSize < 0) {
            throw new IllegalArgumentException("Предполагаемый размер не может быть отрицательным");
        }

        String recommendation = recommendImplementation(scenario);

        if (recommendation.equals("LinkedList")) {

            return new LinkedList<>();
        }

        return new ArrayList<>(estimatedSize);
    }

    public void compareScenarios(
            UsageScenario first,
            UsageScenario second
    ) {

        validateScenario(first);
        validateScenario(second);

        System.out.println("\n========================================");
        System.out.println("СРАВНЕНИЕ СЦЕНАРИЕВ");
        System.out.println("========================================");

        System.out.println("\nПервый сценарий: " + first.getName());

        System.out.println("Рекомендация: " + recommendImplementation(first));

        System.out.println("\nВторой сценарий: " + second.getName());

        System.out.println("Рекомендация: " + recommendImplementation(second));

        System.out.println("\nОценки первого сценария:");

        System.out.println("ArrayList: " + calculateArrayListScore(first));

        System.out.println("LinkedList: " + calculateLinkedListScore(first));

        System.out.println("\nОценки второго сценария:");

        System.out.println("ArrayList: " + calculateArrayListScore(second));

        System.out.println("LinkedList: " + calculateLinkedListScore(second));
    }

    public UsageScenario createCacheScenario() {

        UsageScenario scenario = new UsageScenario("Кэш данных",
                "Хранение данных с частым доступом по индексу");

        scenario.setFrequentRandomAccess(true);
        scenario.setFrequentAddToEnd(true);
        scenario.setMemorySensitive(true);
        scenario.setKnownSize(true);

        return scenario;
    }

    public UsageScenario createMessageQueueScenario() {

        UsageScenario scenario = new UsageScenario("Очередь сообщений",
                "Добавление сообщений в конец и извлечение из начала");

        scenario.setFrequentAddToEnd(true);
        scenario.setQueueOperationsNeeded(true);

        return scenario;
    }

    public UsageScenario createHistoryScenario() {

        UsageScenario scenario = new UsageScenario("История операций",
                "Добавление новых операций в начало и удаление старых");

        scenario.setFrequentAddToBeginning(true);
        scenario.setFrequentAddToEnd(true);

        return scenario;
    }

    public UsageScenario createConfigurationScenario() {

        UsageScenario scenario = new UsageScenario("Справочник конфигурации",
                "Хранение справочных данных с частым доступом по индексу");

        scenario.setFrequentRandomAccess(true);
        scenario.setMemorySensitive(true);
        scenario.setKnownSize(true);

        return scenario;
    }

    public void demonstrateProperUsage(UsageScenario scenario) {

        validateScenario(scenario);

        System.out.println("\n========================================");
        System.out.println("ПРАВИЛЬНОЕ ИСПОЛЬЗОВАНИЕ LIST");
        System.out.println("========================================");

        List<String> list;

        if (scenario.isFrequentAddToBeginning() || scenario.isQueueOperationsNeeded()) {

            list = new LinkedList<>();

            System.out.println("Используем LinkedList.");

            list.add("Первый элемент");
            list.add("Второй элемент");
            list.add("Третий элемент");

            System.out.println("Исходный список: " + list);

            list.add(0, "Новый первый элемент");

            System.out.println("После добавления в начало: " + list);

            list.add("Новый последний элемент");

            System.out.println("После добавления в конец: " + list);

            list.remove(0);

            System.out.println("После удаления первого элемента: " + list);

        } else {

            list = new ArrayList<>();

            System.out.println("Используем ArrayList.");

            list.add("Java");
            list.add("Spring");
            list.add("Hibernate");

            System.out.println("Исходный список: " + list);

            System.out.println("Элемент с индексом 1: " + list.get(1));

            list.set(1, "Spring Boot");

            System.out.println("После изменения элемента: " + list);

            list.add("PostgreSQL");

            System.out.println("После добавления в конец: " + list);
        }

        System.out.println("Рекомендация анализатора: " + recommendImplementation(scenario));
    }

    public void demonstrateImproperUsage(UsageScenario scenario) {

        validateScenario(scenario);

        System.out.println("\n========================================");
        System.out.println("НЕПРАВИЛЬНОЕ ИСПОЛЬЗОВАНИЕ LIST");
        System.out.println("========================================");

        if (scenario.isQueueOperationsNeeded()) {

            System.out.println("Используем ArrayList вместо LinkedList " + "для реализации очереди.");

            List<String> queue = new ArrayList<>();

            queue.add("Сообщение 1");
            queue.add("Сообщение 2");
            queue.add("Сообщение 3");

            System.out.println("Исходная очередь: " + queue);

            queue.add("Сообщение 4");

            System.out.println("Добавили сообщение в конец: " + queue);

            queue.remove(0);

            System.out.println("Удалили сообщение из начала: " + queue);

            System.out.println(
                    "Недостаток: удаление первого элемента ArrayList "
                            + "имеет сложность O(n), поскольку остальные "
                            + "элементы необходимо сдвинуть."
            );

        } else if (scenario.isFrequentAddToBeginning()) {

            System.out.println(
                    "Используем ArrayList при частом добавлении " + "элементов в начало.");

            List<String> list = new ArrayList<>();

            list.add("Элемент 1");
            list.add("Элемент 2");
            list.add("Элемент 3");

            System.out.println("Исходный список: " + list);

            list.add(0, "Новый элемент");

            System.out.println("После добавления в начало: " + list);

            System.out.println("Недостаток: ArrayList сдвигает все существующие " + "элементы. Сложность операции O(n).");

        } else if (scenario.isFrequentRandomAccess()) {

            System.out.println("Используем LinkedList при частом доступе по индексу.");

            List<Integer> list = new LinkedList<>();

            for (int i = 0; i < 10; i++) {
                list.add(i);
            }

            System.out.println("Исходный список: " + list);

            System.out.println("Последовательный доступ по индексам:");

            for (int i = 0; i < list.size(); i++) {

                System.out.println("Индекс " + i + ": " + list.get(i));
            }

            System.out.println(
                    "Недостаток: каждый вызов get(i) требует " + "перемещения по узлам LinkedList. "
                            + "Полный проход по индексам имеет сложность O(n²).");

        } else {

            System.out.println("Для данного сценария нет явно неподходящей операции.");

            System.out.println("Выбор реализации следует делать с учётом " + "реальной нагрузки.");
        }
    }

    public UsageScenario createTextEditorScenario() {

        UsageScenario scenario = new UsageScenario("Текстовый редактор",
                "Частый доступ к символам по индексу; " + "вставка и удаление выполняются реже");

        scenario.setFrequentRandomAccess(true);

        return scenario;
    }

    public void demonstrateTextEditor() {

        System.out.println("\n========================================");
        System.out.println("ТЕКСТОВЫЙ РЕДАКТОР");
        System.out.println("========================================");

        UsageScenario scenario = createTextEditorScenario();

        List<Object> text = createRecommendedList(scenario);

        String initialText = "HELLO";

        for (char character : initialText.toCharArray()) {
            text.add(character);
        }

        System.out.println("Исходный текст: " + text);

        System.out.println("Символ с индексом 1: " + text.get(1));

        text.set(1, 'A');

        System.out.println("После изменения символа: " + text);

        text.add(2, 'X');

        System.out.println("После вставки символа: " + text);

        text.remove(2);

        System.out.println("После удаления символа: " + text);

        System.out.println("Рекомендация: " + recommendImplementation(scenario));

        System.out.println(
                "Примечание: вставка и удаление в середине ArrayList "
                        + "имеют сложность O(n). Если редактор часто "
                        + "изменяет текст около уже установленного курсора, "
                        + "может быть полезен LinkedList с ListIterator. "
                        + "Однако поиск позиции в LinkedList по индексу "
                        + "занимает O(n)."
        );
    }

    public UsageScenario createLruCacheScenario() {

        UsageScenario scenario = new UsageScenario("LRU-кэш",
                "Перемещение недавно использованных элементов в начало");

        scenario.setFrequentAddToBeginning(true);
        scenario.setFrequentAddToEnd(true);
        scenario.setQueueOperationsNeeded(true);

        return scenario;
    }

    public void demonstrateLruCache() {

        System.out.println("\n========================================");
        System.out.println("LRU-КЭШ");
        System.out.println("========================================");

        UsageScenario scenario = createLruCacheScenario();

        List<Object> cache = createRecommendedList(scenario);

        cache.add("A");
        cache.add("B");
        cache.add("C");

        System.out.println("Исходный кэш: " + cache);

        String recentlyUsed = "B";

        cache.remove(recentlyUsed);
        cache.add(0, recentlyUsed);

        System.out.println("После обращения к B: " + cache);

        System.out.println("Рекомендация: " + recommendImplementation(scenario));

        System.out.println(
                "Примечание: перемещение уже найденного узла "
                        + "в LinkedList может выполняться за O(1), "
                        + "но поиск элемента по значению через remove(Object) "
                        + "занимает O(n). Для промышленного LRU-кэша "
                        + "обычно используют LinkedHashMap."
        );
    }

    public UsageScenario createStreamProcessingScenario() {

        UsageScenario scenario = new UsageScenario("Обработка потоковых данных",
                "Последовательное добавление и чтение элементов");

        scenario.setFrequentAddToEnd(true);
        scenario.setMemorySensitive(true);

        return scenario;
    }

    public void demonstrateStreamProcessing() {

        System.out.println("\n========================================");
        System.out.println("ОБРАБОТКА ПОТОКОВЫХ ДАННЫХ");
        System.out.println("========================================");

        UsageScenario scenario = createStreamProcessingScenario();

        List<Object> data = createRecommendedList(scenario);

        for (int i = 1; i <= 5; i++) {
            data.add(i * 10);
        }

        System.out.println("Полученные данные: " + data);

        System.out.println("Обработка данных:");

        for (Object value : data) {
            System.out.println("Обработано значение: " + value);
        }

        System.out.println("Рекомендация: " + recommendImplementation(scenario));
    }

    public void checkContradictions(UsageScenario scenario) {

        validateScenario(scenario);

        System.out.println("\n========================================");
        System.out.println("ПРОВЕРКА ПРОТИВОРЕЧИВЫХ ТРЕБОВАНИЙ");
        System.out.println("========================================");

        System.out.println("Сценарий: " + scenario.getName());

        boolean hasWarnings = false;

        if (scenario.isFrequentRandomAccess() && scenario.isFrequentAddToBeginning()) {

            hasWarnings = true;

            System.out.println(
                    "1. Конфликт требований: частый доступ по индексу "
                            + "и частое добавление в начало. "
                            + "ArrayList лучше подходит для доступа по индексу, "
                            + "LinkedList — для добавления в начало."
            );
        }

        if (scenario.isMemorySensitive() && scenario.isFrequentAddToBeginning()) {

            hasWarnings = true;

            System.out.println(
                    "2. Конфликт требований: экономия памяти "
                            + "и частое добавление в начало. "
                            + "ArrayList обычно экономичнее по памяти, "
                            + "LinkedList эффективнее при вставке в начало."
            );
        }

        if (scenario.isMemorySensitive() && scenario.isQueueOperationsNeeded()) {

            hasWarnings = true;

            System.out.println(
                    "3. Конфликт требований: экономия памяти "
                            + "и операции очереди. "
                            + "ArrayList обычно расходует меньше памяти, "
                            + "LinkedList эффективнее удаляет элементы "
                            + "из начала."
            );
        }

        if (scenario.isFrequentRandomAccess() && scenario.isQueueOperationsNeeded()) {

            hasWarnings = true;

            System.out.println(
                    "4. Конфликт требований: частый доступ по индексу "
                            + "и операции очереди. "
                            + "ArrayList быстрее при доступе по индексу, "
                            + "LinkedList эффективнее при удалении "
                            + "элементов из начала."
            );
        }

        if (!hasWarnings) {

            System.out.println("Явных конфликтов между характеристиками не обнаружено.");
        }

        System.out.println(
                "\nВажно: конфликт требований не означает, "
                        + "что сценарий невозможно реализовать. "
                        + "Это означает, что разные операции требуют "
                        + "разных преимуществ структур данных. "
                        + "Окончательный выбор зависит от частоты операций "
                        + "и реальной нагрузки."
        );
    }

    public void generateReport(List<UsageScenario> scenarios) {

        Objects.requireNonNull(scenarios, "Список сценариев не должен быть null");

        for (UsageScenario scenario : scenarios) {
            validateScenario(scenario);
        }

        System.out.println("\n========================================");
        System.out.println("ОБЩИЙ ОТЧЁТ ПО СЦЕНАРИЯМ");
        System.out.println("========================================");

        if (scenarios.isEmpty()) {

            System.out.println("Список сценариев пуст.");

            return;
        }

        int arrayListRecommendations = 0;
        int linkedListRecommendations = 0;
        int anyRecommendations = 0;

        for (UsageScenario scenario : scenarios) {

            String recommendation = recommendImplementation(scenario);

            int arrayListScore = calculateArrayListScore(scenario);
            int linkedListScore = calculateLinkedListScore(scenario);

            System.out.println("\n----------------------------------------");

            System.out.println("Сценарий: " + scenario.getName());

            System.out.println("ArrayList: " + arrayListScore + " баллов");

            System.out.println("LinkedList: " + linkedListScore + " баллов");

            System.out.println("Рекомендация: " + recommendation);

            switch (recommendation) {

                case "ArrayList" -> arrayListRecommendations++;

                case "LinkedList" -> linkedListRecommendations++;

                default -> anyRecommendations++;
            }
        }

        System.out.println("\n========================================");
        System.out.println("ИТОГИ ОТЧЁТА");
        System.out.println("========================================");

        System.out.println("Всего сценариев: " + scenarios.size());

        System.out.println("Рекомендаций ArrayList: " + arrayListRecommendations);

        System.out.println("Рекомендаций LinkedList: " + linkedListRecommendations);

        System.out.println("Любая реализация: " + anyRecommendations);
    }

    private void validateScenario(UsageScenario scenario) {

        Objects.requireNonNull(scenario, "Сценарий не должен быть null");
    }

    public static void main(String[] args) {

        ListAnalyzer analyzer = new ListAnalyzer();

        System.out.println("========================================");
        System.out.println("АНАЛИЗ И ВЫБОР РЕАЛИЗАЦИИ LIST");
        System.out.println("========================================");

        UsageScenario cacheScenario = analyzer.createCacheScenario();

        UsageScenario queueScenario = analyzer.createMessageQueueScenario();

        UsageScenario historyScenario = analyzer.createHistoryScenario();

        UsageScenario configurationScenario = analyzer.createConfigurationScenario();


        UsageScenario textEditorScenario = analyzer.createTextEditorScenario();

        UsageScenario lruScenario = analyzer.createLruCacheScenario();

        UsageScenario streamScenario = analyzer.createStreamProcessingScenario();

        List<UsageScenario> scenarios = new ArrayList<>();

        scenarios.add(cacheScenario);
        scenarios.add(queueScenario);
        scenarios.add(historyScenario);
        scenarios.add(configurationScenario);
        scenarios.add(textEditorScenario);
        scenarios.add(lruScenario);
        scenarios.add(streamScenario);

        System.out.println("\n========================================");
        System.out.println("АНАЛИЗ СЦЕНАРИЕВ");
        System.out.println("========================================");

        for (UsageScenario scenario : scenarios) {

            System.out.println(analyzer.getRecommendationReason(scenario));
        }

        System.out.println("\n========================================");
        System.out.println("СОЗДАНИЕ РЕКОМЕНДОВАННЫХ СПИСКОВ");
        System.out.println("========================================");

        for (UsageScenario scenario : scenarios) {

            List<Object> list = analyzer.createRecommendedList(scenario);

            System.out.println(scenario.getName() + " -> " + list.getClass().getSimpleName());
        }

        System.out.println("\n========================================");
        System.out.println("СОЗДАНИЕ ОПТИМИЗИРОВАННЫХ СПИСКОВ");
        System.out.println("========================================");

        for (UsageScenario scenario : scenarios) {

            List<Object> list = analyzer.createOptimizedList(scenario, 100);

            System.out.println(scenario.getName() + " -> " + list.getClass().getSimpleName() + ", размер: 100");
        }

        analyzer.compareScenarios(cacheScenario, queueScenario);

        analyzer.compareScenarios(historyScenario, configurationScenario);

        analyzer.demonstrateProperUsage(cacheScenario);

        analyzer.demonstrateProperUsage(queueScenario);

        analyzer.demonstrateImproperUsage(cacheScenario);

        analyzer.demonstrateImproperUsage(queueScenario);

        analyzer.demonstrateImproperUsage(historyScenario);

        analyzer.demonstrateTextEditor();

        analyzer.demonstrateLruCache();

        analyzer.demonstrateStreamProcessing();

        UsageScenario mixedScenario = new UsageScenario(
                "Смешанный сценарий",
                "Одновременный доступ по индексу, "
                        + "добавление в начало, "
                        + "экономия памяти и операции очереди"
        );

        mixedScenario.setFrequentRandomAccess(true);
        mixedScenario.setFrequentAddToBeginning(true);
        mixedScenario.setFrequentAddToEnd(true);
        mixedScenario.setQueueOperationsNeeded(true);
        mixedScenario.setMemorySensitive(true);
        mixedScenario.setKnownSize(true);

        analyzer.checkContradictions(mixedScenario);

        analyzer.generateReport(scenarios);

        System.out.println("\n========================================");
        System.out.println("ПРОВЕРКА ГРАНИЧНЫХ СЛУЧАЕВ");
        System.out.println("========================================");

        try {

            analyzer.recommendImplementation(null);

        } catch (NullPointerException exception) {

            System.out.println("Проверка null-сценария: " + exception.getMessage());
        }

        try {

            analyzer.createOptimizedList(cacheScenario, -1);

        } catch (IllegalArgumentException exception) {

            System.out.println("Проверка отрицательного размера: " + exception.getMessage());
        }

        try {

            new UsageScenario("", "Описание");

        } catch (IllegalArgumentException exception) {

            System.out.println("Проверка пустого названия: " + exception.getMessage());
        }

        try {

            new UsageScenario("Название", " ");

        } catch (IllegalArgumentException exception) {

            System.out.println("Проверка пустого описания: " + exception.getMessage());
        }

        try {

            analyzer.compareScenarios(cacheScenario, null);

        } catch (NullPointerException exception) {

            System.out.println("Проверка null при сравнении: " + exception.getMessage());
        }

        try {

            analyzer.generateReport(null);

        } catch (NullPointerException exception) {

            System.out.println("Проверка null при создании отчёта: " + exception.getMessage());
        }

        try {

            List<UsageScenario> invalidScenarios = new ArrayList<>();

            invalidScenarios.add(cacheScenario);
            invalidScenarios.add(null);

            analyzer.generateReport(invalidScenarios);

        } catch (NullPointerException exception) {

            System.out.println("Проверка null внутри списка сценариев: " + exception.getMessage());
        }

        System.out.println("\n========================================");
        System.out.println("ДЕМОНСТРАЦИЯ ЗАВЕРШЕНА");
        System.out.println("========================================");
    }
}
