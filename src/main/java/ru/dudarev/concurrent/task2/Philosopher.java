package ru.dudarev.concurrent.task2;

import java.util.concurrent.ThreadLocalRandom;

public class Philosopher implements Runnable {

    private final int id;
    private final Fork leftFork;
    private final Fork rightFork;
    private final int meals;

    public Philosopher(int id, Fork leftFork, Fork rightFork, int meals) {
        this.id = id;
        this.leftFork = leftFork;
        this.rightFork = rightFork;
        this.meals = meals;
    }

    @Override
    public void run() {
        Fork firstFork = leftFork.getId() < rightFork.getId() ? leftFork : rightFork;
        Fork secondFork = leftFork.getId() < rightFork.getId() ? rightFork : leftFork;

        try {
            for (int i = 0; i < meals; i++) {
                think();

                System.out.println("Философ " + id + " пытается взять вилки...");

                firstFork.pickUp();
                try {
                    secondFork.pickUp();
                    try {
                        System.out.println("Философ " + id + " взял вилки "
                                + firstFork.getId() + " и " + secondFork.getId());
                        eat();
                    } finally {
                        secondFork.putDown();
                    }
                } finally {
                    firstFork.putDown();
                }

                System.out.println("Философ " + id + " положил вилки.");
            }

            System.out.println("Философ " + id + " закончил есть.");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Философ " + id + " был прерван.");
        }
    }

    private void think() throws InterruptedException {
        System.out.println("Философ " + id + " размышляет...");
        Thread.sleep(ThreadLocalRandom.current().nextInt(500, 1001));
    }

    private void eat() throws InterruptedException {
        System.out.println("Философ " + id + " ест...");
        Thread.sleep(ThreadLocalRandom.current().nextInt(500, 1001));
    }
}
