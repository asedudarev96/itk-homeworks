package ru.dudarev.generics.task2;

public class ContainerDemo {

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("       ДЕМОНСТРАЦИЯ GENERIC CONTAINER");
        System.out.println("========================================");

        System.out.println("\n1. СОЗДАНИЕ КОНТЕЙНЕРОВ");

        Container<String> stringContainer = new Container<>("Привет");

        Container<Integer> numberContainer = new Container<>(42);

        Container<Double> doubleContainer = new Container<>(3.14);

        Container<String> emptyContainer = new Container<>();

        System.out.println("Строковый контейнер: " + stringContainer);
        System.out.println("Числовой контейнер: " + numberContainer);
        System.out.println("Контейнер Double: " + doubleContainer);
        System.out.println("Пустой контейнер: " + emptyContainer);

        System.out.println("Пуст ли stringContainer: " + stringContainer.isEmpty());

        System.out.println("Пуст ли emptyContainer: " + emptyContainer.isEmpty());

        System.out.println("\n2. СОХРАНЕНИЕ И ПОЛУЧЕНИЕ ЗНАЧЕНИЙ");

        emptyContainer.put("Java Generics");

        System.out.println("После сохранения: " + emptyContainer);
        System.out.println("Полученное значение: " + emptyContainer.get());

        numberContainer.put(100);

        System.out.println("После обновления числа: " + numberContainer.get());


        System.out.println("\n3. ПРЕОБРАЗОВАНИЕ СОДЕРЖИМОГО");

        Container<Integer> stringLength = stringContainer.transform(String::length);

        System.out.println("Исходный контейнер: " + stringContainer);

        System.out.println("Контейнер с длиной строки: " + stringLength);

        Container<String> numberToString = numberContainer.transform(number -> String.valueOf(number));

        System.out.println("Преобразование Integer в String: " + numberToString);

        emptyContainer.clear();

        Container<String> transformedEmpty = emptyContainer.transform(String::toUpperCase);

        System.out.println("Преобразование пустого контейнера: " + transformedEmpty);

        System.out.println("\n4. ПРОВЕРКА СОДЕРЖИМОГО ПО УСЛОВИЮ");

        Container<Integer> ageContainer = new Container<>(25);

        boolean isAdult = ageContainer.check(age -> age >= 18);

        boolean isYoung = ageContainer.check(age -> age < 18);

        System.out.println("Возраст: " + ageContainer.get());
        System.out.println("Возраст не меньше 18: " + isAdult);
        System.out.println("Возраст меньше 18: " + isYoung);

        Container<String> languageContainer = new Container<>("Java");

        boolean startsWithJ = languageContainer.check(language -> language.startsWith("J"));

        System.out.println("Язык: " + languageContainer.get());
        System.out.println("Начинается с J: " + startsWithJ);

        System.out.println("Проверка пустого контейнера: " + emptyContainer.check(value -> true));


        System.out.println("\n5. СОЗДАНИЕ ПАРЫ");

        Pair<String, Integer> nameAndAge = stringContainer.pairWith(25);

        System.out.println("Созданная пара: " + nameAndAge);
        System.out.println("Первое значение: " + nameAndAge.getFirst());
        System.out.println("Второе значение: " + nameAndAge.getSecond());

        System.out.println("\n6. ОБМЕН ЗНАЧЕНИЙ ПАРЫ");

        Pair<Integer, String> swappedPair = nameAndAge.swap();

        System.out.println("Исходная пара: " + nameAndAge);
        System.out.println("Пара после обмена: " + swappedPair);

        System.out.println("\n7. ПРЕОБРАЗОВАНИЕ ОБОИХ ЗНАЧЕНИЙ");

        Pair<String, Integer> product = new Pair<>("Laptop", 1000);

        Pair<Integer, String> transformedPair =
                product.transformBoth(String::length, price -> price + " рублей");

        System.out.println("Исходная пара: " + product);
        System.out.println("Преобразованная пара: " + transformedPair);

        System.out.println("\n8. СОЗДАНИЕ КОНТЕЙНЕРА ЧЕРЕЗ UTILS");

        Container<String> utilityContainer = ContainerUtils.of("Spring Framework");

        System.out.println("Созданный контейнер: " + utilityContainer);

        System.out.println("\n9. КОПИРОВАНИЕ МЕЖДУ КОНТЕЙНЕРАМИ");

        Container<String> source = new Container<>("Java");

        Container<Object> destination = new Container<>();

        ContainerUtils.copy(destination, source);

        System.out.println("Исходный контейнер: " + source);
        System.out.println("Контейнер назначения: " + destination);

        Container<Integer> integerSource = new Container<>(500);

        Container<Number> numberDestination = new Container<>();

        ContainerUtils.copy(numberDestination, integerSource);

        System.out.println("Копирование Integer в Number: " + numberDestination);

        System.out.println("\n10. ОБЪЕДИНЕНИЕ КОНТЕЙНЕРОВ");

        Container<String> first = new Container<>("Java");

        Container<Integer> second = new Container<>(18);

        Pair<String, Integer> combined = ContainerUtils.combine(first, second);

        System.out.println("Первый контейнер: " + first);
        System.out.println("Второй контейнер: " + second);
        System.out.println("Объединённая пара: " + combined);

        System.out.println("\n11. РАБОТА С ЧИСЛОВЫМИ ТИПАМИ");

        Container<Integer> integerContainer = new Container<>(100);

        Container<Double> decimalContainer = new Container<>(25.5);

        Container<Long> longContainer = new Container<>(1000L);

        System.out.println("Integer: " + ContainerUtils.sumNumbers(integerContainer));

        System.out.println("Double: " + ContainerUtils.sumNumbers(decimalContainer));

        System.out.println("Long: " + ContainerUtils.sumNumbers(longContainer));

        Container<Number> nullNumberContainer = new Container<>();

        System.out.println("Пустой числовой контейнер: " + ContainerUtils.sumNumbers(nullNumberContainer));

        System.out.println("\n12. СРАВНЕНИЕ КОНТЕЙНЕРОВ");

        Container<String> firstString = new Container<>("Apple");

        Container<String> secondString = new Container<>("Banana");

        int stringComparison = ContainerUtils.compare(firstString, secondString);

        System.out.println("Первое значение: " + firstString.get());

        System.out.println("Второе значение: " + secondString.get());

        System.out.println("Результат сравнения строк: " + stringComparison);

        Container<Integer> firstNumber = new Container<>(100);

        Container<Integer> secondNumber = new Container<>(50);

        int numberComparison = ContainerUtils.compare(firstNumber, secondNumber);

        System.out.println("Результат сравнения чисел: " + numberComparison);

        Container<String> nullFirst = new Container<>();

        Container<String> nullSecond = new Container<>();

        System.out.println("Сравнение двух пустых контейнеров: " + ContainerUtils.compare(nullFirst, nullSecond));

        System.out.println("\n13. ОЧИСТКА КОНТЕЙНЕРА");

        Container<String> clearContainer = new Container<>("Данные для удаления");

        System.out.println("До очистки: " + clearContainer);
        System.out.println("Пуст ли контейнер: " + clearContainer.isEmpty());

        clearContainer.clear();

        System.out.println("После очистки: " + clearContainer);
        System.out.println("Пуст ли контейнер: " + clearContainer.isEmpty());

        System.out.println("\n14. ПРОВЕРКА ОБРАБОТКИ ОШИБОК");

        try {
            Container<String> invalidContainer = new Container<>("Java");

            invalidContainer.transform(null);

        } catch (NullPointerException e) {
            System.out.println("Ошибка преобразования: " + e.getMessage());
        }

        try {
            Container<Integer> invalidContainer =
                    new Container<>(10);

            invalidContainer.check(null);

        } catch (NullPointerException e) {
            System.out.println("Ошибка проверки условия: " + e.getMessage());
        }

        System.out.println("\n========================================");
        System.out.println("        ДЕМОНСТРАЦИЯ ЗАВЕРШЕНА");
        System.out.println("========================================");
    }
}

