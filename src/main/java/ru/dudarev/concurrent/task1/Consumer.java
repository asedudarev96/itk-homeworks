package ru.dudarev.concurrent.task1;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

public class Consumer implements Runnable {

    private final BlockingQueue<Integer> queue;
    private static final int POISON_PILL = 0;

    public Consumer(BlockingQueue<Integer> queue) {
        this.queue = queue;
    }

    @Override
    public void run() {
        try {
            while (true) {
                int number = queue.take();

                if (number == POISON_PILL) {
                    break;
                }

                System.out.println("Потребитель обработал: " + number);

                Thread.sleep(ThreadLocalRandom.current().nextInt(800, 1201));
            }

            System.out.println("Потребитель завершил работу");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Потребитель был прерван");
        }
    }
}
