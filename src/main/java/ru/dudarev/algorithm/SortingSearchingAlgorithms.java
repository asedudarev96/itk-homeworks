package ru.dudarev.algorithm;

import java.util.Arrays;
import java.util.Random;

public class SortingSearchingAlgorithms {

    public static class OperationCounter {

        private long comparisons;
        private long writes;

        public void incrementComparisons() {
            comparisons++;
        }

        public void incrementWrites() {
            writes++;
        }

        public long getComparisons() {
            return comparisons;
        }

        public long getWrites() {
            return writes;
        }

        public long getTotalOperations() {
            return comparisons + writes;
        }

        public void reset() {
            comparisons = 0;
            writes = 0;
        }

        @Override
        public String toString() {
            return "Сравнения: " + comparisons
                    + ", записи: " + writes
                    + ", всего операций: " + getTotalOperations();
        }
    }

    public int linearSearch(int[] array, int target) {
        return linearSearch(array, target, new OperationCounter());
    }

    public int linearSearch(int[] array, int target, OperationCounter counter) {
        if (array == null || counter == null) {
            throw new IllegalArgumentException("Массив и счётчик не должны быть null");
        }

        counter.reset();

        for (int i = 0; i < array.length; i++) {

            counter.incrementComparisons();

            if (array[i] == target) {
                return i;
            }
        }

        return -1;
    }


    public int binarySearch(int[] array, int target) {
        return binarySearch(array, target, new OperationCounter());
    }

    public int binarySearch(int[] array, int target, OperationCounter counter) {
        if (array == null || counter == null) {
            throw new IllegalArgumentException("Массив и счётчик не должны быть null");
        }

        counter.reset();

        int left = 0;
        int right = array.length - 1;

        while (left <= right) {

            int mid = left + (right - left) / 2;

            counter.incrementComparisons();

            if (array[mid] == target) {
                return mid;
            }

            counter.incrementComparisons();

            if (array[mid] < target) {
                left = mid + 1;
            } else {
                right = mid - 1;
            }
        }

        return -1;
    }

    public void insertionSort(int[] array) {
        insertionSort(array, new OperationCounter(), false);
    }

    public void insertionSort(int[] array, OperationCounter counter, boolean showSteps) {
        if (array == null || counter == null) {
            throw new IllegalArgumentException("Массив и счётчик не должны быть null");
        }

        counter.reset();

        if (showSteps) {
            System.out.println("Начальный массив: " + Arrays.toString(array));
        }

        for (int i = 1; i < array.length; i++) {

            int key = array[i];
            int j = i - 1;

            while (j >= 0) {

                counter.incrementComparisons();

                if (array[j] <= key) {
                    break;
                }

                array[j + 1] = array[j];
                counter.incrementWrites();

                j--;
            }

            array[j + 1] = key;
            counter.incrementWrites();

            if (showSteps) {
                System.out.println("Шаг " + i + ": " + Arrays.toString(array));
            }
        }
    }

    public void mergeSort(int[] array) {
        mergeSort(array, new OperationCounter(), false);
    }

    public void mergeSort(int[] array, OperationCounter counter, boolean showSteps) {
        if (array == null || counter == null) {
            throw new IllegalArgumentException("Массив и счётчик не должны быть null");
        }

        counter.reset();

        if (showSteps) {
            System.out.println("Начальный массив: " + Arrays.toString(array));
        }

        if (array.length > 1) {
            mergeSort(array, 0, array.length - 1, counter, showSteps);
        }
    }

    private void mergeSort(int[] array, int left, int right, OperationCounter counter, boolean showSteps) {
        if (left >= right) {
            return;
        }

        int mid = left + (right - left) / 2;

        mergeSort(array, left, mid, counter, showSteps);
        mergeSort(array, mid + 1, right, counter, showSteps);

        merge(array, left, mid, right, counter);

        if (showSteps) {
            System.out.println("Объединение [" + left + ".." + right + "]: " + Arrays.toString(array));
        }
    }

    private void merge(int[] array, int left, int mid, int right, OperationCounter counter) {
        int leftSize = mid - left + 1;
        int rightSize = right - mid;

        int[] leftArray = new int[leftSize];
        int[] rightArray = new int[rightSize];

        for (int i = 0; i < leftSize; i++) {
            leftArray[i] = array[left + i];
            counter.incrementWrites();
        }

        for (int j = 0; j < rightSize; j++) {
            rightArray[j] = array[mid + 1 + j];
            counter.incrementWrites();
        }

        int i = 0;
        int j = 0;
        int k = left;

        while (i < leftSize && j < rightSize) {

            counter.incrementComparisons();

            if (leftArray[i] <= rightArray[j]) {
                array[k] = leftArray[i++];
            } else {
                array[k] = rightArray[j++];
            }

            counter.incrementWrites();
            k++;
        }

        while (i < leftSize) {
            array[k++] = leftArray[i++];
            counter.incrementWrites();
        }

        while (j < rightSize) {
            array[k++] = rightArray[j++];
            counter.incrementWrites();
        }
    }

    public void insertionSort(String[] array) {
        if (array == null) {
            throw new IllegalArgumentException("Массив не должен быть null");
        }

        for (int i = 1; i < array.length; i++) {

            String key = array[i];
            int j = i - 1;

            while (j >= 0 && array[j].compareTo(key) > 0) {
                array[j + 1] = array[j];
                j--;
            }

            array[j + 1] = key;
        }
    }

    public void mergeSort(String[] array) {
        if (array == null) {
            throw new IllegalArgumentException("Массив не должен быть null");
        }

        if (array.length > 1) {
            mergeSort(array, 0, array.length - 1);
        }
    }

    private void mergeSort(String[] array, int left, int right) {
        if (left >= right) {
            return;
        }

        int mid = left + (right - left) / 2;

        mergeSort(array, left, mid);
        mergeSort(array, mid + 1, right);

        merge(array, left, mid, right);
    }

    private void merge(String[] array, int left, int mid, int right) {
        String[] leftArray = Arrays.copyOfRange(array, left, mid + 1);

        String[] rightArray = Arrays.copyOfRange(array, mid + 1, right + 1);

        int i = 0;
        int j = 0;
        int k = left;

        while (i < leftArray.length && j < rightArray.length) {

            if (leftArray[i].compareTo(rightArray[j]) <= 0) {
                array[k++] = leftArray[i++];
            } else {
                array[k++] = rightArray[j++];
            }
        }

        while (i < leftArray.length) {
            array[k++] = leftArray[i++];
        }

        while (j < rightArray.length) {
            array[k++] = rightArray[j++];
        }
    }

    private void testEdgeCases() {

        System.out.println("\n=== ГРАНИЧНЫЕ СЛУЧАИ ===");

        int[] emptyArray = {};
        int[] singleArray = {42};
        int[] duplicateArray = {5, 2, 5, 1, 2};
        int[] negativeArray = {-10, 5, -3, 0, 8};

        System.out.println("Поиск в пустом массиве: " + linearSearch(emptyArray, 10));

        System.out.println("Поиск единственного элемента: " + linearSearch(singleArray, 42));

        System.out.println("Поиск отсутствующего элемента: " + linearSearch(singleArray, 100));

        System.out.println("Бинарный поиск одного элемента: " + binarySearch(singleArray, 42));

        System.out.println("Бинарный поиск в пустом массиве: " + binarySearch(emptyArray, 10));

        insertionSort(emptyArray);
        mergeSort(singleArray);

        System.out.println("Сортировка массива с дубликатами: " + Arrays.toString(duplicateArray));

        insertionSort(duplicateArray);

        System.out.println("После сортировки вставками: " + Arrays.toString(duplicateArray));

        mergeSort(negativeArray);

        System.out.println("Сортировка отрицательных чисел: " + Arrays.toString(negativeArray));

        int[] alreadySorted = {1, 2, 3, 4, 5};

        insertionSort(alreadySorted);

        System.out.println("Уже отсортированный массив: " + Arrays.toString(alreadySorted));

        int[] reverseSorted = {5, 4, 3, 2, 1};

        mergeSort(reverseSorted);

        System.out.println("Обратно отсортированный массив: " + Arrays.toString(reverseSorted));
    }

    private void demonstrateVisualization() {

        System.out.println("\n=== ВИЗУАЛИЗАЦИЯ СОРТИРОВКИ ===");

        int[] insertionArray = {5, 3, 8, 1, 2};

        System.out.println("\nСортировка вставками:");

        insertionSort(insertionArray, new OperationCounter(), true);

        int[] mergeArray = {5, 3, 8, 1, 2};

        System.out.println("\nСортировка слиянием:");

        mergeSort(mergeArray, new OperationCounter(), true);
    }

    private void benchmark() {

        final int WARMUP_ROUNDS = 5;
        final int MEASUREMENT_ROUNDS = 9;

        int[] sizes = {1000, 3000, 5000};

        Random random = new Random(42);

        System.out.println("\n=== ИЗМЕРЕНИЕ ПРОИЗВОДИТЕЛЬНОСТИ ===");

        System.out.println("Прогрев JVM: " + WARMUP_ROUNDS + " запусков");

        System.out.println("Измерения: " + MEASUREMENT_ROUNDS + " запусков");


        int[][] testData = new int[sizes.length][];

        for (int i = 0; i < sizes.length; i++) {

            testData[i] = new int[sizes[i]];

            for (int j = 0; j < sizes[i]; j++) {
                testData[i][j] = random.nextInt(100000);
            }
        }

        for (int[] original : testData) {

            for (int i = 0; i < WARMUP_ROUNDS; i++) {

                int[] insertionArray = original.clone();
                int[] mergeArray = original.clone();

                insertionSort(insertionArray);
                mergeSort(mergeArray);
            }
        }

        System.out.println("\nПрогрев завершён.");

        System.out.printf(
                "%-12s %-22s %-22s %-15s%n",
                "Размер",
                "Вставки (мс)",
                "Слияние (мс)",
                "Ускорение"
        );

        for (int i = 0; i < sizes.length; i++) {

            int[] original = testData[i];

            long[] insertionTimes = new long[MEASUREMENT_ROUNDS];

            long[] mergeTimes = new long[MEASUREMENT_ROUNDS];

            for (int round = 0; round < MEASUREMENT_ROUNDS; round++) {

                int[] insertionArray = original.clone();
                int[] mergeArray = original.clone();

                if (round % 2 == 0) {

                    long start = System.nanoTime();

                    insertionSort(insertionArray);

                    insertionTimes[round] = System.nanoTime() - start;

                    start = System.nanoTime();

                    mergeSort(mergeArray);

                    mergeTimes[round] = System.nanoTime() - start;

                } else {

                    long start = System.nanoTime();

                    mergeSort(mergeArray);

                    mergeTimes[round] = System.nanoTime() - start;

                    start = System.nanoTime();

                    insertionSort(insertionArray);

                    insertionTimes[round] = System.nanoTime() - start;
                }

                if (!Arrays.equals(insertionArray, mergeArray)) {
                    throw new IllegalStateException("Результаты сортировки не совпадают!");
                }
            }

            double insertionMedian = calculateMedian(insertionTimes) / 1_000_000.0;

            double mergeMedian = calculateMedian(mergeTimes) / 1_000_000.0;

            double speedup = mergeMedian > 0 ? insertionMedian / mergeMedian : 0;

            System.out.printf(
                    "%-12d %-22.3f %-22.3f %-15.2fx%n",
                    sizes[i],
                    insertionMedian,
                    mergeMedian,
                    speedup
            );
        }

        System.out.println("\nПроверка: результаты обоих алгоритмов совпадают.");

        System.out.println("Время указано по медиане измерений.");
    }

    private long calculateMedian(long[] times) {

        long[] sortedTimes = times.clone();

        Arrays.sort(sortedTimes);

        int middle = sortedTimes.length / 2;

        if (sortedTimes.length % 2 == 0) {
            return sortedTimes[middle - 1] / 2
                    + sortedTimes[middle] / 2
                    + (sortedTimes[middle - 1] % 2
                    + sortedTimes[middle] % 2) / 2;
        }

        return sortedTimes[middle];
    }

    public static void main(String[] args) {

        SortingSearchingAlgorithms algorithms = new SortingSearchingAlgorithms();

        OperationCounter counter = new OperationCounter();

        int[] testArray = {64, 34, 25, 12, 22, 11, 90, 5};

        int[] sortedArray = {5, 11, 12, 22, 25, 34, 64, 90};

        System.out.println("========================================");

        System.out.println("   АЛГОРИТМЫ СОРТИРОВКИ И ПОИСКА");

        System.out.println("========================================");


        System.out.println("\n1. ЛИНЕЙНЫЙ ПОИСК");

        int linearResult = algorithms.linearSearch(testArray, 22, counter);

        System.out.println("Индекс элемента 22: " + linearResult);

        System.out.println(counter);

        System.out.println("\n2. БИНАРНЫЙ ПОИСК");

        int binaryResult = algorithms.binarySearch(sortedArray, 25, counter);

        System.out.println("Индекс элемента 25: " + binaryResult);

        System.out.println(counter);

        System.out.println("\n3. СОРТИРОВКА ВСТАВКАМИ");

        int[] insertionArray = testArray.clone();

        algorithms.insertionSort(insertionArray, counter, false);

        System.out.println("Результат: " + Arrays.toString(insertionArray));

        System.out.println(counter);

        System.out.println("\n4. СОРТИРОВКА СЛИЯНИЕМ");

        int[] mergeArray = testArray.clone();

        algorithms.mergeSort(mergeArray, counter, false);

        System.out.println("Результат: " + Arrays.toString(mergeArray));

        System.out.println(counter);


        System.out.println("\n5. СОРТИРОВКА СТРОК");

        String[] words = {"Java", "Python", "C++", "JavaScript", "Go"};

        String[] insertionWords = words.clone();
        String[] mergeWords = words.clone();

        algorithms.insertionSort(insertionWords);
        algorithms.mergeSort(mergeWords);

        System.out.println("Сортировка вставками: " + Arrays.toString(insertionWords));

        System.out.println("Сортировка слиянием: " + Arrays.toString(mergeWords));

        System.out.println("\n6. ВРЕМЕННАЯ СЛОЖНОСТЬ");

        System.out.println("Линейный поиск: O(n)");
        System.out.println("Бинарный поиск: O(log n)");

        System.out.println("Сортировка вставками:");
        System.out.println("  Лучший случай: O(n)");
        System.out.println("  Средний случай: O(n²)");
        System.out.println("  Худший случай: O(n²)");

        System.out.println("Сортировка слиянием: O(n log n)");

        algorithms.testEdgeCases();

        algorithms.demonstrateVisualization();

        algorithms.benchmark();

        System.out.println("\n========================================");

        System.out.println("   ТЕСТИРОВАНИЕ ЗАВЕРШЕНО");

        System.out.println("========================================");
    }
}
