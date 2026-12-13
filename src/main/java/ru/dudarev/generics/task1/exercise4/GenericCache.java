package ru.dudarev.generics.task1.exercise4;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class GenericCache<K, V> {

    private final Map<K, V> cache;

    public GenericCache() {
        this.cache = new HashMap<>();
    }

    public void put(K key, V value) {
        Objects.requireNonNull(key, "Ключ не должен быть null");
        Objects.requireNonNull(value, "Значение не должно быть null");

        cache.put(key, value);
    }

    public Optional<V> get(K key) {
        Objects.requireNonNull(key, "Ключ не должен быть null");

        return Optional.ofNullable(cache.get(key));
    }

    public <T> Optional<T> getAsType(K key, Class<T> type) {
        Objects.requireNonNull(key, "Ключ не должен быть null");
        Objects.requireNonNull(type, "Тип не должен быть null");

        V value = cache.get(key);

        if (type.isInstance(value)) {
            return Optional.of(type.cast(value));
        }

        return Optional.empty();
    }

    public Optional<V> remove(K key) {
        Objects.requireNonNull(key, "Ключ не должен быть null");

        return Optional.ofNullable(cache.remove(key));
    }

    public void clear() {
        cache.clear();
    }

    public int size() {
        return cache.size();
    }

    public Set<K> getAllKeys() {
        return Set.copyOf(cache.keySet());
    }

    @Override
    public String toString() {
        return cache.toString();
    }
}

