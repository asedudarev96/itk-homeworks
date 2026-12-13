package ru.dudarev.jdbc.demo;

import ru.dudarev.jdbc.ProductionConfig;
import ru.dudarev.jdbc.model.Book;

import java.util.List;
import java.util.Optional;

public class ProductionConfigDemo {

    public static void main(String[] args) {
        ProductionConfig config = new ProductionConfig();

        try {
            System.out.println("========================================");
            System.out.println("          PRODUCTION CONFIG");
            System.out.println("========================================");

            System.out.println("\n1. МОНИТОРИНГ ПУЛА СОЕДИНЕНИЙ");

            ProductionConfig.PoolStatistics statistics = config.getPoolStatistics();

            System.out.println("Активных соединений: " + statistics.activeConnections());
            System.out.println("Свободных соединений: " + statistics.idleConnections());
            System.out.println("Всего соединений: " + statistics.totalConnections());
            System.out.println("Ожидающих потоков: " + statistics.threadsAwaitingConnection());

            System.out.println("\n2. КЭШИРОВАНИЕ КНИГ");

            int bookId = 6;

            Optional<Book> firstRequest = config.getBookById(bookId);

            System.out.println("Первый запрос: " + firstRequest.orElse(null));
            System.out.println("Размер кэша: " + config.getCacheSize());

            Optional<Book> secondRequest = config.getBookById(bookId);

            System.out.println("Второй запрос: " + secondRequest.orElse(null));

            boolean cached = firstRequest.isPresent() && secondRequest.isPresent()
                    && firstRequest.get() == secondRequest.get();

            System.out.println("Объект получен из кэша: " + cached);

            config.invalidateBook(bookId);

            System.out.println("Кэш после инвалидации: " + config.getCacheSize());

            System.out.println("\n3. ИНДЕКСЫ БАЗЫ ДАННЫХ");

            config.ensurePerformanceIndexes();

            List<String> bookIndexes = config.getTableIndexes("books");

            List<String> loanIndexes = config.getTableIndexes("book_loans");

            System.out.println("Индексы таблицы books:");

            for (String index : bookIndexes) {
                System.out.println("- " + index);
            }

            System.out.println("\nИндексы таблицы book_loans:");

            for (String index : loanIndexes) {
                System.out.println("- " + index);
            }

            System.out.println("\n4. ОЧИСТКА КЭША");

            config.clearCache();

            System.out.println("Размер кэша после очистки: " + config.getCacheSize());

            System.out.println("\n========================================");
            System.out.println("       АНАЛИЗ ЗАВЕРШЁН");
            System.out.println("========================================");

        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
