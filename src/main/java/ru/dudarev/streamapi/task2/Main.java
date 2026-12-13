package ru.dudarev.streamapi.task2;


import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;

public class Main {

    public static void main(String[] args) {

        List<Integer> numbers = List.of(
                12, 55, 42, 7, 89,
                66, 33, 2, 18, 91,
                50, 47, 76, 28, 5,
                100, 64, 39, 81, 24,
                73, 16, 58, 95, 40
        );

        System.out.println("========================================");
        System.out.println("       STREAM API - АНАЛИЗ ЧИСЕЛ");
        System.out.println("========================================");

        System.out.println("\nИсходный список:");
        System.out.println(numbers);

        List<Integer> evenNumbers = numbers.stream()
                .filter(number -> number % 2 == 0)
                .toList();

        System.out.println("\n1. Чётные числа:");
        System.out.println(evenNumbers);

        List<Integer> numbersGreaterThan50 = numbers.stream()
                .filter(number -> number > 50)
                .toList();

        System.out.println("\n2. Числа больше 50:");
        System.out.println(numbersGreaterThan50);

        OptionalDouble average = numbers.stream()
                .filter(number -> number > 50)
                .mapToInt(Integer::intValue)
                .average();

        System.out.println("\n3. Среднее значение чисел больше 50:");
        if (average.isPresent()) {
            System.out.printf("%.2f%n", average.getAsDouble());
        } else {
            System.out.println("Нет чисел для вычисления среднего");
        }

        OptionalInt max = numbers.stream()
                .mapToInt(Integer::intValue)
                .max();

        System.out.println("\n4. Максимальное число:");
        if (max.isPresent()) {
            System.out.println(max.getAsInt());
        } else {
            System.out.println("Список пуст");
        }

        OptionalInt min = numbers.stream()
                .mapToInt(Integer::intValue)
                .min();

        System.out.println("\n5. Минимальное число:");
        if (min.isPresent()) {
            System.out.println(min.getAsInt());
        } else {
            System.out.println("Список пуст");
        }
    }
}
