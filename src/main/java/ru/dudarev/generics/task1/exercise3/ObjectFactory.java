package ru.dudarev.generics.task1.exercise3;

import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

public class ObjectFactory {

    private ObjectFactory() {
    }

    public static <T> T createInstance(Class<T> type) {

        Objects.requireNonNull(type, "Тип класса не должен быть null");

        try {
            return type.getDeclaredConstructor().newInstance();

        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException("У класса отсутствует конструктор без параметров: " + type.getName(), e);

        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {

            throw new IllegalStateException("Не удалось создать экземпляр класса: " + type.getName(), e);
        }
    }

    @SafeVarargs
    public static <T> List<T> createListWithElements(T... elements) {

        Objects.requireNonNull(elements, "Массив элементов не должен быть null");

        return new ArrayList<>(Arrays.asList(elements));
    }

    public static <T> T[] createArrayFromList(List<T> list, Class<T> type) {

        Objects.requireNonNull(list, "Список не должен быть null");
        Objects.requireNonNull(type, "Тип массива не должен быть null");

        @SuppressWarnings("unchecked")
        T[] array = (T[]) java.lang.reflect.Array.newInstance(type, list.size());

        return list.toArray(array);
    }

    public static <T> List<T> copyList(List<T> list) {

        Objects.requireNonNull(list, "Список не должен быть null");

        return new ArrayList<>(list);
    }

    public static <T, U> Pair<T, U> createPair(T first, U second) {

        return new Pair<>(first, second);
    }
}

