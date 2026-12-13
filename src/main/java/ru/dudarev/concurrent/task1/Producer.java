package ru.dudarev.concurrent.task1;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ThreadLocalRandom;

public class Producer implements Runnable {

    private final BlockingQueue<Integer> queue;
    private static final int POISON_PILL = 0;

    public Producer(BlockingQueue<Integer> queue) {
        this.queue = queue;
    }

    @Override
    public void run() {
        try {
            for (int i = 1; i <= 20; i++) {
                queue.put(i);
                System.out.println("Производитель добавил: " + i);

                Thread.sleep(ThreadLocalRandom.current().nextInt(300, 701));
            }

            queue.put(POISON_PILL);
            System.out.println("Производитель завершил работу");

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Производитель был прерван");
        }
    }
}
