package ru.dudarev.concurrent.task1;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class Main {

    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<Integer> queue = new ArrayBlockingQueue<>(5);

        Thread producer = new Thread(new Producer(queue), "Producer");
        Thread consumer = new Thread(new Consumer(queue), "Consumer");

        System.out.println("========================================");
        System.out.println("   PRODUCER - CONSUMER");
        System.out.println("========================================");

        producer.start();
        consumer.start();

        producer.join();
        consumer.join();

        System.out.println("\nВсе числа обработаны. Программа завершена.");
    }
}
