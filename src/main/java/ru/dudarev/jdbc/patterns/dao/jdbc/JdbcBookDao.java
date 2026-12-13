package ru.dudarev.jdbc.patterns.dao.jdbc;

import ru.dudarev.jdbc.patterns.dao.BookDao;
import ru.dudarev.jdbc.patterns.dto.BookSearchCriteria;
import ru.dudarev.jdbc.patterns.exception.DataAccessException;
import ru.dudarev.jdbc.patterns.model.Author;
import ru.dudarev.jdbc.patterns.model.Book;
import ru.dudarev.jdbc.patterns.model.Genre;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class JdbcBookDao implements BookDao {

    private static final Logger LOGGER = Logger.getLogger(JdbcBookDao.class.getName());

    private static final String SELECT_COLUMNS = """
            SELECT b.id, b.isbn, b.title,
                   a.id AS author_id, a.name AS author_name,
                   b.genre, b.publication_year, b.description,
                   b.available_copies, b.total_copies
            FROM books b
            JOIN authors a ON b.author_id = a.id
            """;

    private final DataSource dataSource;

    public JdbcBookDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<Book> findById(int id) {
        String sql = SELECT_COLUMNS + " WHERE b.id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw handleException("Ошибка поиска книги по ID: " + id, e);
        }
    }

    @Override
    public Optional<Book> findByIsbn(String isbn) {
        String sql = SELECT_COLUMNS + " WHERE b.isbn = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, isbn);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw handleException("Ошибка поиска книги по ISBN: " + isbn, e);
        }
    }

    @Override
    public List<Book> findAll() {
        String sql = SELECT_COLUMNS + " ORDER BY b.id";
        List<Book> books = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                books.add(mapRow(resultSet));
            }

            return books;

        } catch (SQLException e) {
            throw handleException("Ошибка получения списка книг", e);
        }
    }

    @Override
    public List<Book> findByAuthorId(int authorId) {
        String sql = SELECT_COLUMNS + " WHERE a.id = ? ORDER BY b.id";
        List<Book> books = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, authorId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    books.add(mapRow(resultSet));
                }
            }

            return books;

        } catch (SQLException e) {
            throw handleException("Ошибка поиска книг автора с ID: " + authorId, e);
        }
    }

    @Override
    public List<Book> search(BookSearchCriteria criteria) {
        StringBuilder sql = new StringBuilder(SELECT_COLUMNS);
        List<Object> parameters = new ArrayList<>();
        List<String> conditions = new ArrayList<>();

        if (criteria.getTitle() != null && !criteria.getTitle().isBlank()) {
            conditions.add("LOWER(b.title) LIKE LOWER(?)");
            parameters.add("%" + criteria.getTitle().trim() + "%");
        }

        if (criteria.getAuthorId() != null) {
            conditions.add("a.id = ?");
            parameters.add(criteria.getAuthorId());
        }

        if (criteria.getYearFrom() != null) {
            conditions.add("b.publication_year >= ?");
            parameters.add(criteria.getYearFrom());
        }

        if (criteria.getYearTo() != null) {
            conditions.add("b.publication_year <= ?");
            parameters.add(criteria.getYearTo());
        }

        if (Boolean.TRUE.equals(criteria.getAvailableOnly())) {
            conditions.add("b.available_copies > 0");
        }

        if (!conditions.isEmpty()) {
            sql.append(" WHERE ");
            sql.append(String.join(" AND ", conditions));
        }

        sql.append(" ORDER BY b.id");

        List<Book> books = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    books.add(mapRow(resultSet));
                }
            }

            return books;

        } catch (SQLException e) {
            throw handleException("Ошибка поиска книг по критериям", e);
        }
    }

    @Override
    public int save(Book book) {
        String sql = """
            INSERT INTO books (
                isbn, title, author, author_id, genre,
                publication_year, description,
                available_copies, total_copies
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, book.getIsbn());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getAuthor().getName());
            statement.setInt(4, book.getAuthor().getId());
            statement.setString(5, book.getGenre().name());
            statement.setInt(6, book.getPublicationYear());
            statement.setString(7, book.getDescription());
            statement.setInt(8, book.getAvailableCopies());
            statement.setInt(9, book.getTotalCopies());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DataAccessException("Не удалось создать книгу",
                        new SQLException("INSERT не добавил ни одной строки"));
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }

                throw new DataAccessException("Не удалось получить ID новой книги",
                        new SQLException("Generated key отсутствует"));
            }

        } catch (SQLException e) {
            throw handleException("Ошибка создания книги", e);
        }
    }

    @Override
    public boolean update(Book book) {
        String sql = """
            UPDATE books
            SET isbn = ?,
                title = ?,
                author = ?,
                author_id = ?,
                genre = ?,
                publication_year = ?,
                description = ?,
                available_copies = ?,
                total_copies = ?
            WHERE id = ?
            """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, book.getIsbn());
            statement.setString(2, book.getTitle());
            statement.setString(3, book.getAuthor().getName());
            statement.setInt(4, book.getAuthor().getId());
            statement.setString(5, book.getGenre().name());
            statement.setInt(6, book.getPublicationYear());
            statement.setString(7, book.getDescription());
            statement.setInt(8, book.getAvailableCopies());
            statement.setInt(9, book.getTotalCopies());
            statement.setInt(10, book.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw handleException("Ошибка обновления книги с ID: " + book.getId(), e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM books WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw handleException("Ошибка удаления книги с ID: " + id, e);
        }
    }

    @Override
    public Optional<Book> findByIdForUpdate(Connection connection, int id) throws SQLException {

        String sql = SELECT_COLUMNS + " WHERE b.id = ? FOR UPDATE OF b";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public boolean updateAvailableCopies(Connection connection, int bookId, int newCount) throws SQLException {

        String sql = """
                UPDATE books
                SET available_copies = ?
                WHERE id = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, newCount);
            statement.setInt(2, bookId);

            return statement.executeUpdate() > 0;
        }
    }

    private Book mapRow(ResultSet resultSet) throws SQLException {
        Author author = new Author(
                resultSet.getInt("author_id"),
                resultSet.getString("author_name")
        );

        return new Book(
                resultSet.getInt("id"),
                resultSet.getString("isbn"),
                resultSet.getString("title"),
                author,
                Genre.valueOf(resultSet.getString("genre")),
                resultSet.getInt("publication_year"),
                resultSet.getString("description"),
                resultSet.getInt("available_copies"),
                resultSet.getInt("total_copies")
        );
    }

    private DataAccessException handleException(String message, SQLException exception) {
        LOGGER.log(Level.SEVERE, message, exception);
        return new DataAccessException(message, exception);
    }
}
