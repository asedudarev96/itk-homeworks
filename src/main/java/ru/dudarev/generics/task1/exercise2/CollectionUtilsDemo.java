package ru.dudarev.generics.task1.exercise2;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class CollectionUtilsDemo {

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("     ДЕМОНСТРАЦИЯ КЛАССА COLLECTIONUTILS");
        System.out.println("========================================");

        System.out.println("\n1. ПОЛУЧЕНИЕ ПЕРВОГО ЭЛЕМЕНТА");

        List<String> languages = Arrays.asList("Java", "Python", "C++", "JavaScript");

        Optional<String> firstLanguage = CollectionUtils.getFirstElement(languages);

        System.out.println("Коллекция: " + languages);
        System.out.println("Первый элемент: " + firstLanguage.orElse("Коллекция пуста"));

        List<Integer> numbers = Arrays.asList(10, 20, 30, 40);

        Optional<Integer> firstNumber = CollectionUtils.getFirstElement(numbers);

        System.out.println("Числа: " + numbers);
        System.out.println("Первое число: " + firstNumber.orElse(-1));

        List<String> emptyList = new ArrayList<>();

        Optional<String> emptyResult = CollectionUtils.getFirstElement(emptyList);

        System.out.println("Пустая коллекция: " + emptyList);
        System.out.println("Результат: " + emptyResult.orElse("Элементы отсутствуют"));

        System.out.println("\n2. ОБЪЕДИНЕНИЕ ДВУХ КОЛЛЕКЦИЙ");

        List<String> firstList = Arrays.asList("Java", "Spring");
        List<String> secondList = Arrays.asList("Hibernate", "Maven");

        List<String> mergedList = CollectionUtils.mergeLists(firstList, secondList);

        System.out.println("Первая коллекция: " + firstList);
        System.out.println("Вторая коллекция: " + secondList);
        System.out.println("Объединённая коллекция: " + mergedList);

        List<Integer> firstNumbers = Arrays.asList(1, 2, 3);
        List<Integer> secondNumbers = Arrays.asList(4, 5, 6);

        List<Integer> mergedNumbers = CollectionUtils.mergeLists(firstNumbers, secondNumbers);

        System.out.println("Объединение чисел: " + mergedNumbers);

        System.out.println("\n3. ФИЛЬТРАЦИЯ ЭЛЕМЕНТОВ ПО ТИПУ");

        List<Object> mixedCollection = Arrays.asList(
                "Java",
                100,
                3.14,
                true,
                "Spring",
                200,
                2.5,
                false
        );

        System.out.println("Исходная коллекция: " + mixedCollection);

        List<String> strings = CollectionUtils.filterByType(mixedCollection, String.class);

        List<Integer> integers = CollectionUtils.filterByType(mixedCollection, Integer.class);

        List<Double> doubles = CollectionUtils.filterByType(mixedCollection, Double.class);

        List<Boolean> booleans = CollectionUtils.filterByType(mixedCollection, Boolean.class);

        System.out.println("Строки: " + strings);
        System.out.println("Целые числа: " + integers);
        System.out.println("Дробные числа: " + doubles);
        System.out.println("Логические значения: " + booleans);

        System.out.println("\n4. СОЗДАНИЕ МАССИВА");

        String[] stringArray = CollectionUtils.createArray(String.class, 3);

        Integer[] integerArray = CollectionUtils.createArray(Integer.class, 5);

        Double[] doubleArray = CollectionUtils.createArray(Double.class, 2);

        System.out.println("Массив String: " + Arrays.toString(stringArray));

        System.out.println("Массив Integer: " + Arrays.toString(integerArray));

        System.out.println("Массив Double: " + Arrays.toString(doubleArray));

        String[] emptyArray = CollectionUtils.createArray(String.class, 0);

        System.out.println("Массив нулевого размера: " + Arrays.toString(emptyArray));

        System.out.println("\n5. ОБМЕН ЭЛЕМЕНТОВ МАССИВА");

        String[] technologies = {"Java", "Spring", "Hibernate", "Maven"};

        System.out.println("До обмена: " + Arrays.toString(technologies));

        CollectionUtils.swap(technologies, 0, 2);

        System.out.println("После обмена: " + Arrays.toString(technologies));

        Integer[] values = {10, 20, 30, 40, 50};

        System.out.println("Числа до обмена: " + Arrays.toString(values));

        CollectionUtils.swap(values, 1, 4);

        System.out.println("Числа после обмена: " + Arrays.toString(values));

        System.out.println("\n6. ПРОВЕРКА ОБРАБОТКИ ОШИБОК");

        try {
            CollectionUtils.createArray(String.class, -1);
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка создания массива: " +
                    e.getMessage());
        }

        try {
            CollectionUtils.swap(technologies, 0, 10);
        } catch (IndexOutOfBoundsException e) {
            System.out.println("Ошибка обмена элементов: " +
                    e.getMessage());
        }

        System.out.println("\n========================================");
        System.out.println("       ДЕМОНСТРАЦИЯ ЗАВЕРШЕНА");
        System.out.println("========================================");
    }
}

