package ru.dudarev.jdbc.demo;

import ru.dudarev.jdbc.DataBatchProcessor;
import ru.dudarev.jdbc.model.Book;
import ru.dudarev.jdbc.model.Page;

import java.nio.file.Path;

public class DataBatchProcessorDemo {

    public static void main(String[] args) {
        DataBatchProcessor processor = new DataBatchProcessor();
        Path importPath = args.length > 0 ? Path.of(args[0]) : Path.of("data/books_import.csv");

        try {
            System.out.println("========================================");
            System.out.println("   DATA BATCH PROCESSOR");
            System.out.println("========================================");

            System.out.println("\n1. ИМПОРТ КНИГ ИЗ CSV");

            int imported = processor.importBooks(importPath);
            System.out.println("Импортировано книг: " + imported);

            System.out.println("\n2. ПОСТРАНИЧНОЕ ПОЛУЧЕНИЕ КНИГ");

            Page<Book> firstPage = processor.getBooksPage(0, 2);

            System.out.println("Страница: " + (firstPage.pageNumber() + 1));
            System.out.println("Размер страницы: " + firstPage.pageSize());
            System.out.println("Всего книг: " + firstPage.totalElements());
            System.out.println("Всего страниц: " + firstPage.totalPages());

            for (Book book : firstPage.content()) {
                System.out.println(book);
            }

            System.out.println("Есть следующая страница: " + firstPage.hasNext());

            System.out.println("\n3. ПОЛУЧЕНИЕ СЛЕДУЮЩЕЙ СТРАНИЦЫ");

            if (firstPage.hasNext()) {
                Page<Book> secondPage = processor.getBooksPage(1, 2);
                for (Book book : secondPage.content()) {
                    System.out.println(book);
                }
            }

            System.out.println("\n4. ЭКСПОРТ КНИГ В CSV");

            Path exportPath = Path.of("data/books_export.csv");
            long exported = processor.exportBooks(exportPath);

            System.out.println("Экспортировано книг: " + exported);
            System.out.println("Файл: " + exportPath.toAbsolutePath());

            System.out.println("\n========================================");
            System.out.println("   ОБРАБОТКА ЗАВЕРШЕНА");
            System.out.println("========================================");

        } catch (Exception e) {
            System.err.println("Ошибка выполнения: " + e.getMessage());
            e.printStackTrace();
        } finally {
            ru.dudarev.jdbc.config.DatabaseConnection.close();
        }
    }
}
