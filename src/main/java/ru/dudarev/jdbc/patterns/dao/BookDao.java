package ru.dudarev.jdbc.patterns.dao;

import ru.dudarev.jdbc.patterns.dto.BookSearchCriteria;
import ru.dudarev.jdbc.patterns.model.Book;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface BookDao {

    Optional<Book> findById(int id);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findAll();

    List<Book> findByAuthorId(int authorId);

    List<Book> search(BookSearchCriteria criteria);

    int save(Book book);

    boolean update(Book book);

    boolean deleteById(int id);

    Optional<Book> findByIdForUpdate(Connection connection, int id)
            throws SQLException;

    boolean updateAvailableCopies(Connection connection, int bookId, int newCount)
            throws SQLException;
}
