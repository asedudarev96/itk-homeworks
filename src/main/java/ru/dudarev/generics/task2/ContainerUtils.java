package ru.dudarev.generics.task2;

import java.util.Objects;

public class ContainerUtils {

    private ContainerUtils() {
    }

    public static <T> Container<T> of(T content) {
        return new Container<>(content);
    }

    public static <T> void copy(Container<? super T> destination, Container<? extends T> source) {

        Objects.requireNonNull(destination, "Контейнер назначения не должен быть null");

        Objects.requireNonNull(source, "Исходный контейнер не должен быть null");

        T content = source.get();

        if (content != null) {
            destination.put(content);
        }
    }

    public static <T, U> Pair<T, U> combine(Container<T> first, Container<U> second) {

        Objects.requireNonNull(first, "Первый контейнер не должен быть null");
        Objects.requireNonNull(second, "Второй контейнер не должен быть null");

        return new Pair<>(first.get(), second.get());
    }

    public static double sumNumbers(Container<? extends Number> numberContainer) {

        Objects.requireNonNull(numberContainer, "Числовой контейнер не должен быть null");

        Number number = numberContainer.get();

        if (number == null) {
            return 0.0;
        }

        return number.doubleValue();
    }

    public static <T extends Comparable<T>> int compare(Container<T> first, Container<T> second) {

        Objects.requireNonNull(first, "Первый контейнер не должен быть null");
        Objects.requireNonNull(second, "Второй контейнер не должен быть null");

        T firstValue = first.get();
        T secondValue = second.get();

        if (firstValue == null && secondValue == null) {
            return 0;
        }

        if (firstValue == null) {
            return -1;
        }

        if (secondValue == null) {
            return 1;
        }

        return firstValue.compareTo(secondValue);
    }
}
