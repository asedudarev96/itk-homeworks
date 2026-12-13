package ru.dudarev.generics.task1.exercise3;


import java.util.Arrays;
import java.util.List;

public class FactoryDemo {

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("       ДЕМОНСТРАЦИЯ КЛАССА OBJECTFACTORY");
        System.out.println("========================================");

        System.out.println("\n1. СОЗДАНИЕ ЭКЗЕМПЛЯРА КЛАССА");

        StringBuilder stringBuilder = ObjectFactory.createInstance(StringBuilder.class);

        System.out.println("Созданный StringBuilder: " + stringBuilder);

        StringBuffer stringBuffer = ObjectFactory.createInstance(StringBuffer.class);

        stringBuffer.append("Java Generics");

        System.out.println("Созданный StringBuffer: " + stringBuffer);

        Example example = ObjectFactory.createInstance(Example.class);

        System.out.println("Созданный Example: " + example);


        System.out.println("\n2. СОЗДАНИЕ СПИСКА ИЗ ЭЛЕМЕНТОВ");

        List<String> languages = ObjectFactory.createListWithElements("Java", "Python", "C++", "JavaScript");

        System.out.println("Список строк: " + languages);

        List<Integer> numbers = ObjectFactory.createListWithElements(10, 20, 30, 40, 50);

        System.out.println("Список чисел: " + numbers);

        List<Double> prices = ObjectFactory.createListWithElements(10.5, 20.75, 30.99);

        System.out.println("Список дробных чисел: " + prices);

        List<String> emptyList = ObjectFactory.createListWithElements();

        System.out.println("Пустой список: " + emptyList);

        System.out.println("\n3. СОЗДАНИЕ МАССИВА ИЗ СПИСКА");

        String[] languageArray = ObjectFactory.createArrayFromList(languages, String.class);

        System.out.println("Массив строк: " + Arrays.toString(languageArray));

        Integer[] numberArray = ObjectFactory.createArrayFromList(numbers, Integer.class);

        System.out.println("Массив чисел: " + Arrays.toString(numberArray));

        Double[] priceArray = ObjectFactory.createArrayFromList(prices, Double.class);

        System.out.println("Массив дробных чисел: " + Arrays.toString(priceArray));

        String[] emptyArray = ObjectFactory.createArrayFromList(emptyList, String.class);

        System.out.println("Пустой массив: " + Arrays.toString(emptyArray));

        System.out.println("\n4. СОЗДАНИЕ КОПИИ СПИСКА");

        List<String> originalList = ObjectFactory.createListWithElements("Spring", "Hibernate", "Maven");

        List<String> copiedList = ObjectFactory.copyList(originalList);

        System.out.println("Исходный список: " + originalList);
        System.out.println("Копия списка: " + copiedList);

        copiedList.add("Docker");

        System.out.println("После изменения копии:");
        System.out.println("Исходный список: " + originalList);
        System.out.println("Изменённая копия: " + copiedList);

        System.out.println("\n5. СОЗДАНИЕ ПАРЫ");

        Pair<String, Integer> user = ObjectFactory.createPair("Alexander", 29);

        System.out.println("Пара String + Integer: " + user);
        System.out.println("Первое значение: " + user.getFirst());
        System.out.println("Второе значение: " + user.getSecond());

        Pair<Integer, Boolean> result = ObjectFactory.createPair(100, true);

        System.out.println("Пара Integer + Boolean: " + result);

        Pair<String, Double> product = ObjectFactory.createPair("Laptop", 999.99);

        System.out.println("Пара String + Double: " + product);

        System.out.println("\n6. ПРОВЕРКА ОБРАБОТКИ ОШИБОК");

        try {
            ObjectFactory.createInstance(NoDefaultConstructor.class);

        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка создания экземпляра: " + e.getMessage());
        }

        try {
            ObjectFactory.copyList(null);

        } catch (NullPointerException e) {
            System.out.println("Ошибка копирования списка: " + e.getMessage());
        }

        System.out.println("\n========================================");
        System.out.println("        ДЕМОНСТРАЦИЯ ЗАВЕРШЕНА");
        System.out.println("========================================");
    }

    static class Example {

        public Example() {
        }

        @Override
        public String toString() {
            return "Экземпляр класса Example";
        }
    }

    static class NoDefaultConstructor {

        public NoDefaultConstructor(String value) {
        }
    }
}

