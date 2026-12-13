package ru.dudarev.streamapi.task3;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Main {

    public static void main(String[] args) {

        List<Book> books = List.of(
                new Book("Java Concurrency", "Alice", 450, 2016),
                new Book("Spring in Action", "Bob", 320, 2018),
                new Book("Effective Java", "Charlie", 416, 2017),
                new Book("Clean Code", "Alice", 464, 2008),
                new Book("Design Patterns", "Bob", 395, 1994),
                new Book("Refactoring", "Charlie", 431, 2018),
                new Book("Java Basics", "Alice", 250, 2020),
                new Book("Spring Boot", "Bob", 380, 2021),
                new Book("Modern Java", "Charlie", 290, 2022),
                new Book("Algorithms", "Alice", 520, 2019)
        );

        System.out.println("========================================");
        System.out.println("       STREAM API - АНАЛИЗ КНИГ");
        System.out.println("========================================");

        System.out.println("\nИсходный список книг:");
        books.forEach(System.out::println);

        List<Book> booksWithMoreThan300Pages = books.stream()
                .filter(book -> book.getPages() > 300)
                .toList();

        System.out.println("\n1. Книги, в которых больше 300 страниц:");
        booksWithMoreThan300Pages.forEach(System.out::println);

        List<Book> booksAfter2015 = books.stream()
                .filter(book -> book.getYear() > 2015)
                .toList();

        System.out.println("\n2. Книги, изданные после 2015 года:");
        booksAfter2015.forEach(System.out::println);

        Map<String, List<Book>> booksByAuthor = books.stream()
                .collect(Collectors.groupingBy(Book::getAuthor));

        System.out.println("\n3. Группировка книг по автору:");

        booksByAuthor.forEach((author, authorBooks) -> {
            System.out.println(author + ":");
            authorBooks.forEach(book ->
                    System.out.println("  " + book.getTitle()));
        });

        Map<String, List<String>> titlesByAuthor = books.stream()
                .collect(Collectors.groupingBy(
                        Book::getAuthor,
                        Collectors.mapping(Book::getTitle, Collectors.toList())
                ));

        System.out.println("\n4. Названия книг каждого автора:");
        titlesByAuthor.forEach((author, titles) ->
                System.out.println(author + ": " + titles));
    }
}
