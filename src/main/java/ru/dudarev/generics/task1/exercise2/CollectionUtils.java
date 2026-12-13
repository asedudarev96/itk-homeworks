package ru.dudarev.generics.task1.exercise2;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class CollectionUtils {

    private CollectionUtils() {
    }

    public static <T> Optional<T> getFirstElement(Collection<T> collection) {

        Objects.requireNonNull(collection, "Коллекция не должна быть null");

        if (collection.isEmpty()) {
            return Optional.empty();
        }

        return Optional.ofNullable(collection.iterator().next());
    }

    public static <T> List<T> mergeLists(Collection<T> first, Collection<T> second) {

        Objects.requireNonNull(first, "Первая коллекция не должна быть null");
        Objects.requireNonNull(second, "Вторая коллекция не должна быть null");

        List<T> result = new ArrayList<>();

        result.addAll(first);
        result.addAll(second);

        return result;
    }

    public static <T> List<T> filterByType(Collection<Object> collection, Class<T> type) {

        Objects.requireNonNull(collection, "Коллекция не должна быть null");
        Objects.requireNonNull(type, "Тип не должен быть null");

        List<T> result = new ArrayList<>();

        for (Object element : collection) {
            if (type.isInstance(element)) {
                result.add(type.cast(element));
            }
        }

        return result;
    }
    @SuppressWarnings("unchecked")
    public static <T> T[] createArray(Class<T> type, int size) {

        Objects.requireNonNull(type, "Тип массива не должен быть null");

        if (size < 0) {
            throw new IllegalArgumentException("Размер массива не может быть отрицательным");
        }

        return (T[]) Array.newInstance(type, size);
    }

    public static <T> void swap(T[] array, int i, int j) {

        Objects.requireNonNull(array, "Массив не должен быть null");

        if (i < 0 || i >= array.length || j < 0 || j >= array.length) {
            throw new IndexOutOfBoundsException("Индексы находятся за пределами массива");
        }

        T temp = array[i];
        array[i] = array[j];
        array[j] = temp;
    }
}
