package ru.dudarev.jdbc.patterns.dao.jdbc;

import ru.dudarev.jdbc.patterns.dao.ReaderDao;
import ru.dudarev.jdbc.patterns.exception.DataAccessException;
import ru.dudarev.jdbc.patterns.model.Reader;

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

public class JdbcReaderDao implements ReaderDao {

    private static final Logger LOGGER = Logger.getLogger(JdbcReaderDao.class.getName());

    private final DataSource dataSource;

    public JdbcReaderDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<Reader> findById(int id) {
        String sql = "SELECT id, name, email FROM readers WHERE id = ?";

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
            throw handleException("Ошибка поиска читателя по ID: " + id, e);
        }
    }

    @Override
    public Optional<Reader> findByEmail(String email) {
        String sql = "SELECT id, name, email FROM readers WHERE email = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw handleException("Ошибка поиска читателя по email: " + email, e);
        }
    }

    @Override
    public List<Reader> findAll() {
        String sql = "SELECT id, name, email FROM readers ORDER BY id";
        List<Reader> readers = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                readers.add(mapRow(resultSet));
            }

            return readers;

        } catch (SQLException e) {
            throw handleException("Ошибка получения списка читателей", e);
        }
    }

    @Override
    public int save(Reader reader) {
        String sql = "INSERT INTO readers (name, email) VALUES (?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, reader.getName());
            statement.setString(2, reader.getEmail());

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new DataAccessException("Не удалось создать читателя",
                        new SQLException("INSERT не добавил ни одной строки"));
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }

                throw new DataAccessException("Не удалось получить ID нового читателя",
                        new SQLException("Generated key отсутствует"));
            }

        } catch (SQLException e) {
            throw handleException("Ошибка создания читателя", e);
        }
    }

    @Override
    public boolean update(Reader reader) {
        String sql = "UPDATE readers SET name = ?, email = ? WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, reader.getName());
            statement.setString(2, reader.getEmail());
            statement.setInt(3, reader.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw handleException("Ошибка обновления читателя с ID: " + reader.getId(), e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM readers WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw handleException("Ошибка удаления читателя с ID: " + id, e);
        }
    }

    private Reader mapRow(ResultSet resultSet) throws SQLException {
        return new Reader(
                resultSet.getInt("id"),
                resultSet.getString("name"),
                resultSet.getString("email")
        );
    }

    private DataAccessException handleException(String message, SQLException exception) {
        LOGGER.log(Level.SEVERE, message, exception);
        return new DataAccessException(message, exception);
    }
}
