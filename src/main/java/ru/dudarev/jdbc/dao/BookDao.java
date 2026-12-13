package ru.dudarev.jdbc.dao;

import ru.dudarev.jdbc.config.DatabaseConnection;
import ru.dudarev.jdbc.model.Book;
import ru.dudarev.jdbc.model.Genre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDao {

    private static final String SELECT_COLUMNS = """
            SELECT id, isbn, title, author, genre, publication_year,
                   description, available_copies, total_copies
            FROM books
            """;

    public Optional<Book> findById(int id) throws SQLException {
        String sql = SELECT_COLUMNS + " WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public Optional<Book> findByIsbn(String isbn) throws SQLException {
        String sql = SELECT_COLUMNS + " WHERE isbn = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, isbn);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public List<Book> findAll() throws SQLException {
        String sql = SELECT_COLUMNS + " ORDER BY id";

        List<Book> books = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                books.add(mapRow(resultSet));
            }
        }

        return books;
    }

    public int save(Book book) throws SQLException {
        String sql = """
                INSERT INTO books (
                    isbn, title, author, genre, publication_year,
                    description, available_copies, total_copies
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, book.getIsbn());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getAuthor());
            statement.setString(4, book.getGenre().name());
            statement.setInt(5, book.getPublicationYear());
            statement.setString(6, book.getDescription());
            statement.setInt(7, book.getAvailableCopies());
            statement.setInt(8, book.getTotalCopies());

            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }

        throw new SQLException("Не удалось получить ID добавленной книги");
    }

    public boolean update(Book book) throws SQLException {
        String sql = """
                UPDATE books
                SET isbn = ?,
                    title = ?,
                    author = ?,
                    genre = ?,
                    publication_year = ?,
                    description = ?,
                    available_copies = ?,
                    total_copies = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, book.getIsbn());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getAuthor());
            statement.setString(4, book.getGenre().name());
            statement.setInt(5, book.getPublicationYear());
            statement.setString(6, book.getDescription());
            statement.setInt(7, book.getAvailableCopies());
            statement.setInt(8, book.getTotalCopies());
            statement.setInt(9, book.getId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean deleteById(int id) throws SQLException {
        String sql = "DELETE FROM books WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;
        }
    }

    public Optional<Book> findByIdForUpdate(Connection connection, int id) throws SQLException {

        String sql = SELECT_COLUMNS + " WHERE id = ? FOR UPDATE";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public boolean updateAvailableCopies(Connection connection, int bookId, int availableCopies) throws SQLException {

        String sql = """
            UPDATE books
            SET available_copies = ?
            WHERE id = ?
              AND ? >= 0
              AND ? <= total_copies
            """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, availableCopies);
            statement.setInt(2, bookId);
            statement.setInt(3, availableCopies);
            statement.setInt(4, availableCopies);

            return statement.executeUpdate() > 0;
        }
    }

    private Book mapRow(ResultSet resultSet) throws SQLException {
        return new Book(
                resultSet.getInt("id"),
                resultSet.getString("isbn"),
                resultSet.getString("title"),
                resultSet.getString("author"),
                Genre.valueOf(resultSet.getString("genre")),
                resultSet.getInt("publication_year"),
                resultSet.getString("description"),
                resultSet.getInt("available_copies"),
                resultSet.getInt("total_copies")
        );
    }
}
