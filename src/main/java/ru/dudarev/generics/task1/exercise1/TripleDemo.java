package ru.dudarev.generics.task1.exercise1;

public class TripleDemo {

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("       ДЕМОНСТРАЦИЯ КЛАССА TRIPLE");
        System.out.println("========================================");

        System.out.println("\n1. СОЗДАНИЕ ПЕРВОЙ TRIPLE");

        Triple<String, Integer, Double> firstTriple = new Triple<>("Java", 18, 3.14);

        System.out.println("Исходная тройка: " + firstTriple);

        System.out.println("Первое значение: " + firstTriple.getFirst());
        System.out.println("Второе значение: " + firstTriple.getSecond());
        System.out.println("Третье значение: " + firstTriple.getThird());

        System.out.println("\n2. СОЗДАНИЕ ВТОРОЙ TRIPLE");

        Triple<Integer, String, Boolean> secondTriple = new Triple<>(100, "Успешно", true);

        System.out.println("Вторая тройка: " + secondTriple);

        System.out.println("Первое значение: " + secondTriple.getFirst());
        System.out.println("Второе значение: " + secondTriple.getSecond());
        System.out.println("Третье значение: " + secondTriple.getThird());


        System.out.println("\n3. ПРЕОБРАЗОВАНИЕ TRIPLE");

        Triple<Integer, String, String> transformedTriple =
                firstTriple.transform(
                        String::length,
                        number -> "Число: " + number,
                        number -> String.format("%.2f", number)
                );

        System.out.println("Исходная тройка: " + firstTriple);

        System.out.println("Преобразованная тройка: " + transformedTriple);

        System.out.println("\n4. ПРЕОБРАЗОВАНИЕ В ДРУГИЕ ТИПЫ");

        Triple<String, Boolean, Integer> anotherTransformation =
                secondTriple.transform(
                        number -> "ID: " + number,
                        String::isEmpty,
                        value -> value ? 1 : 0
                );

        System.out.println("Исходная тройка: " + secondTriple);

        System.out.println("Новая тройка: "
                + anotherTransformation);

        System.out.println("\n5. СТАТИЧЕСКИЙ МЕТОД CREATE()");

        Triple<String, Integer, Double> createdTriple = Triple.create("Spring", 21, 4.5);

        System.out.println("Созданная тройка: " + createdTriple);

        System.out.println("\n6. ОДИНАКОВЫЕ ТИПЫ");

        Triple<Integer, Integer, Integer> numbers = Triple.create(10, 20, 30);

        System.out.println("Тройка чисел: " + numbers);

        System.out.println("\n========================================");
        System.out.println("          ДЕМОНСТРАЦИЯ ЗАВЕРШЕНА");
        System.out.println("========================================");
    }
}

