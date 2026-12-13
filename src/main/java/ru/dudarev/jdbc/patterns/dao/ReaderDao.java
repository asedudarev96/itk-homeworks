package ru.dudarev.jdbc.patterns.dao;

import ru.dudarev.jdbc.patterns.model.Reader;

import java.util.List;
import java.util.Optional;

public interface ReaderDao {

    Optional<Reader> findById(int id);

    Optional<Reader> findByEmail(String email);

    List<Reader> findAll();

    int save(Reader reader);

    boolean update(Reader reader);

    boolean deleteById(int id);
}
