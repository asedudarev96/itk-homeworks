package ru.dudarev.generics.task2;

import java.util.Objects;
import java.util.function.Function;

public class Pair<First, Second> {

    private final First first;
    private final Second second;

    public Pair(First first, Second second) {
        this.first = first;
        this.second = second;
    }

    public First getFirst() {
        return first;
    }

    public Second getSecond() {
        return second;
    }

    public Pair<Second, First> swap() {
        return new Pair<>(second, first);
    }

    public <NewFirst, NewSecond> Pair<NewFirst, NewSecond> transformBoth(
            Function<First, NewFirst> firstConverter,
            Function<Second, NewSecond> secondConverter) {

        Objects.requireNonNull(firstConverter, "Первый преобразователь не должен быть null");

        Objects.requireNonNull(secondConverter, "Второй преобразователь не должен быть null");

        NewFirst newFirst = firstConverter.apply(first);
        NewSecond newSecond = secondConverter.apply(second);

        return new Pair<>(newFirst, newSecond);
    }

    @Override
    public String toString() {
        return "Pair{" +
                "first=" + first +
                ", second=" + second +
                '}';
    }
}

