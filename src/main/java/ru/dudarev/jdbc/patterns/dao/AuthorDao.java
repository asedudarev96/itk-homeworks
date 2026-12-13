package ru.dudarev.jdbc.patterns.dao;

import ru.dudarev.jdbc.patterns.model.Author;

import java.util.List;
import java.util.Optional;

public interface AuthorDao {

    Optional<Author> findById(int id);

    Optional<Author> findByName(String name);

    List<Author> findAll();

    int save(Author author);

    boolean update(Author author);

    boolean deleteById(int id);
}
