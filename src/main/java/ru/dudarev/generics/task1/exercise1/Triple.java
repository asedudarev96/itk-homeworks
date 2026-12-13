package ru.dudarev.generics.task1.exercise1;

import java.util.function.Function;

/**
 * Универсальный контейнер для трех значений разных типов.
 *
 * @param <A> тип первого значения
 * @param <B> тип второго значения
 * @param <C> тип третьего значения
 */
public class Triple<A, B, C> {

    private final A first;
    private final B second;
    private final C third;

    /**
     * Конструктор для создания тройки значений.
     */
    public Triple(A first, B second, C third) {
        this.first = first;
        this.second = second;
        this.third = third;
    }

    /**
     * Возвращает первое значение.
     */
    public A getFirst() {
        return first;
    }

    /**
     * Возвращает второе значение.
     */
    public B getSecond() {
        return second;
    }

    /**
     * Возвращает третье значение.
     */
    public C getThird() {
        return third;
    }

    /**
     * Преобразует все три значения и возвращает новую Triple.
     */
    public <X, Y, Z> Triple<X, Y, Z> transform(
            Function<A, X> firstFunc,
            Function<B, Y> secondFunc,
            Function<C, Z> thirdFunc) {

        return new Triple<>(
                firstFunc.apply(first),
                secondFunc.apply(second),
                thirdFunc.apply(third)
        );
    }

    /**
     * Статический generic-метод для создания Triple.
     */
    public static <X, Y, Z> Triple<X, Y, Z> create(
            X first,
            Y second,
            Z third) {

        return new Triple<>(first, second, third);
    }

    @Override
    public String toString() {
        return "Triple{" +
                "first=" + first +
                ", second=" + second +
                ", third=" + third +
                '}';
    }
}

