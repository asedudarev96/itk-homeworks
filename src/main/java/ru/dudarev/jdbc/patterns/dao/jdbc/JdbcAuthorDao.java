package ru.dudarev.jdbc.patterns.dao.jdbc;

import ru.dudarev.jdbc.patterns.dao.AuthorDao;
import ru.dudarev.jdbc.patterns.exception.DataAccessException;
import ru.dudarev.jdbc.patterns.model.Author;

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

public class JdbcAuthorDao implements AuthorDao {

    private static final Logger LOGGER = Logger.getLogger(JdbcAuthorDao.class.getName());

    private final DataSource dataSource;

    public JdbcAuthorDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<Author> findById(int id) {
        String sql = "SELECT id, name FROM authors WHERE id = ?";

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
            throw handleException("Ошибка поиска автора по ID: " + id, e);
        }
    }

    @Override
    public Optional<Author> findByName(String name) {
        String sql = "SELECT id, name FROM authors WHERE name = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw handleException("Ошибка поиска автора по имени: " + name, e);
        }
    }

    @Override
    public List<Author> findAll() {
        String sql = "SELECT id, name FROM authors ORDER BY id";
        List<Author> authors = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                authors.add(mapRow(resultSet));
            }

            return authors;

        } catch (SQLException e) {
            throw handleException("Ошибка получения списка авторов", e);
        }
    }

    @Override
    public int save(Author author) {
        String sql = "INSERT INTO authors (name) VALUES (?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, author.getName());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DataAccessException("Не удалось создать автора",
                        new SQLException("INSERT не добавил ни одной строки"));
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                throw new DataAccessException("Не удалось получить ID нового автора",
                        new SQLException("Generated key отсутствует"));
            }

        } catch (SQLException e) {
            throw handleException("Ошибка создания автора", e);
        }
    }

    @Override
    public boolean update(Author author) {
        String sql = "UPDATE authors SET name = ? WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, author.getName());
            statement.setInt(2, author.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw handleException("Ошибка обновления автора с ID: " + author.getId(), e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM authors WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw handleException("Ошибка удаления автора с ID: " + id, e);
        }
    }

    private Author mapRow(ResultSet resultSet) throws SQLException {
        return new Author(resultSet.getInt("id"), resultSet.getString("name"));
    }

    private DataAccessException handleException(String message, SQLException exception) {
        LOGGER.log(Level.SEVERE, message, exception);
        return new DataAccessException(message, exception);
    }
}
