package ru.dudarev.generics.task1.exercise4;

import java.util.Optional;
import java.util.Set;

public class CacheDemo {

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("       ДЕМОНСТРАЦИЯ КЛАССА GENERICCACHE");
        System.out.println("========================================");

        System.out.println("\n1. СОЗДАНИЕ КЭША И ДОБАВЛЕНИЕ ЭЛЕМЕНТОВ");

        GenericCache<String, String> userCache = new GenericCache<>();

        userCache.put("user1", "Alexander");
        userCache.put("user2", "Dmitry");
        userCache.put("user3", "Ivan");

        System.out.println("Кэш пользователей: " + userCache);
        System.out.println("Количество записей: " + userCache.size());

        userCache.put("user1", "Alexander Updated");

        System.out.println("После обновления user1: " + userCache);

        System.out.println("\n2. ПОЛУЧЕНИЕ ЗНАЧЕНИЯ ПО КЛЮЧУ");

        Optional<String> user = userCache.get("user1");

        System.out.println("Значение user1: " + user.orElse("Пользователь не найден"));

        Optional<String> missingUser = userCache.get("user99");

        System.out.println("Значение user99: " + missingUser.orElse("Пользователь не найден"));

        System.out.println("\n3. ПОЛУЧЕНИЕ ЗНАЧЕНИЯ С ПРОВЕРКОЙ ТИПА");

        GenericCache<String, Object> mixedCache = new GenericCache<>();

        mixedCache.put("name", "Java");
        mixedCache.put("version", 18);
        mixedCache.put("rating", 4.9);
        mixedCache.put("active", true);

        System.out.println("Исходный кэш: " + mixedCache);

        Optional<String> name = mixedCache.getAsType("name", String.class);

        Optional<Integer> version = mixedCache.getAsType("version", Integer.class);

        Optional<Double> rating = mixedCache.getAsType("rating", Double.class);

        Optional<Boolean> active = mixedCache.getAsType("active", Boolean.class);

        System.out.println("Строка: " + name.orElse("Неверный тип или ключ отсутствует"));

        System.out.println("Число: " + version.orElse(-1));

        System.out.println("Рейтинг: " + rating.orElse(-1.0));

        System.out.println("Активность: " + active.orElse(false));

        Optional<Integer> wrongType = mixedCache.getAsType("name", Integer.class);

        System.out.println("Неверный тип: " + wrongType.orElse(-1));

        System.out.println("\n4. УДАЛЕНИЕ ЭЛЕМЕНТА ПО КЛЮЧУ");

        System.out.println("Кэш до удаления: " + userCache);

        Optional<String> removedUser = userCache.remove("user2");

        System.out.println("Удалённое значение: " + removedUser.orElse("Пользователь не найден"));

        System.out.println("Кэш после удаления: " + userCache);

        Optional<String> missingRemovedUser = userCache.remove("user99");

        System.out.println("Удаление отсутствующего ключа: " + missingRemovedUser.orElse("Ключ не найден"));

        System.out.println("\n5. ПОЛУЧЕНИЕ ВСЕХ КЛЮЧЕЙ");

        Set<String> keys = userCache.getAllKeys();

        System.out.println("Все ключи кэша: " + keys);
        System.out.println("Количество ключей: " + keys.size());


        System.out.println("\n6. ПОЛНАЯ ОЧИСТКА КЭША");

        System.out.println("Кэш до очистки: " + userCache);

        userCache.clear();

        System.out.println("Кэш после очистки: " + userCache);
        System.out.println("Количество записей: " + userCache.size());

        System.out.println("\n7. ПРОВЕРКА РАБОТЫ С РАЗНЫМИ ТИПАМИ");

        GenericCache<Integer, Double> priceCache = new GenericCache<>();

        priceCache.put(101, 199.99);
        priceCache.put(102, 299.99);
        priceCache.put(103, 499.99);

        System.out.println("Кэш цен: " + priceCache);

        Optional<Double> price = priceCache.get(102);

        System.out.println("Цена товара 102: " + price.orElse(0.0));

        System.out.println("Количество товаров: " + priceCache.size());

        System.out.println("\n8. ПРОВЕРКА ОБРАБОТКИ ОШИБОК");

        try {
            userCache.put(null, "Test");

        } catch (NullPointerException e) {
            System.out.println("Ошибка добавления: " + e.getMessage());
        }

        try {
            userCache.get(null);

        } catch (NullPointerException e) {
            System.out.println("Ошибка получения: " + e.getMessage());
        }

        System.out.println("\n========================================");
        System.out.println("        ДЕМОНСТРАЦИЯ ЗАВЕРШЕНА");
        System.out.println("========================================");
    }
}

