package ru.dudarev.concurrent.task2;

import java.util.ArrayList;
import java.util.List;

public class Main {

    private static final int PHILOSOPHERS_COUNT = 5;
    private static final int MEALS_COUNT = 3;

    public static void main(String[] args) throws InterruptedException {
        List<Fork> forks = new ArrayList<>();
        List<Thread> philosophers = new ArrayList<>();

        for (int i = 0; i < PHILOSOPHERS_COUNT; i++) {
            forks.add(new Fork(i + 1));
        }

        System.out.println("========================================");
        System.out.println("       DINING PHILOSOPHERS");
        System.out.println("========================================");

        for (int i = 0; i < PHILOSOPHERS_COUNT; i++) {
            Fork leftFork = forks.get(i);
            Fork rightFork = forks.get((i + 1) % PHILOSOPHERS_COUNT);

            Philosopher philosopher = new Philosopher(i + 1, leftFork, rightFork, MEALS_COUNT);

            philosophers.add(new Thread(philosopher, "Philosopher-" + (i + 1)));
        }

        for (Thread philosopher : philosophers) {
            philosopher.start();
        }

        for (Thread philosopher : philosophers) {
            philosopher.join();
        }

        System.out.println("\nВсе философы закончили есть. Программа завершена.");
    }
}
