package ru.dudarev.generics.task2;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

public class Container<T> {

    private T content;

    public Container(T content) {
        this.content = content;
    }

    public Container() {
        this.content = null;
    }

    public void put(T item) {
        this.content = item;
    }

    public T get() {
        return content;
    }

    public boolean isEmpty() {
        return content == null;
    }

    public void clear() {
        content = null;
    }

    public <R> Container<R> transform(Function<T, R> converter) {

        Objects.requireNonNull(converter, "Преобразователь не должен быть null");

        if (content == null) {
            return new Container<>();
        }

        R converted = converter.apply(content);

        return new Container<>(converted);
    }

    public boolean check(Predicate<T> condition) {

        Objects.requireNonNull(condition, "Условие не должно быть null");

        if (content == null) {
            return false;
        }

        return condition.test(content);
    }

    public <U> Pair<T, U> pairWith(U other) {
        return new Pair<>(content, other);
    }

    @Override
    public String toString() {
        return "Container{" +
                "content=" + content +
                '}';
    }
}

