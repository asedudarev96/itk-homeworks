package ru.dudarev.jdbc.model;

import java.util.Objects;

public class Reader {

    private final int id;
    private final String name;
    private final String email;

    public Reader(int id, String name, String email) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "Имя читателя не может быть null");
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Reader reader)) {
            return false;
        }

        return id == reader.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Reader{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                '}';
    }
}
