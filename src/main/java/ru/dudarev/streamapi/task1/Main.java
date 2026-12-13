package ru.dudarev.streamapi.task1;


import java.util.Arrays;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        List<String> students = List.of("Alice", "Bob", "Charlie", "Diana", "Eve");

        String[] lastNames = {"Smith", "Johnson", "Williams", "Brown", "Jones"};

        System.out.println("========================================");
        System.out.println("       STREAM API - СОЗДАНИЕ ПОТОКОВ");
        System.out.println("========================================");

        System.out.println("\n1. Поток из коллекции через collection.stream():");

        students.stream()
                .map(String::toUpperCase)
                .forEach(name -> System.out.println("Collection: " + name));

        System.out.println("\n2. Поток через Stream.of():");

        java.util.stream.Stream.of(
                        "Alice", "Bob", "Charlie", "Diana", "Eve")
                .map(String::toUpperCase)
                .forEach(name -> System.out.println("Stream.of: " + name));

        System.out.println("\n3. Поток из массива через Arrays.stream():");

        Arrays.stream(lastNames)
                .map(String::toUpperCase)
                .forEach(name -> System.out.println("Arrays.stream: " + name));
    }
}

