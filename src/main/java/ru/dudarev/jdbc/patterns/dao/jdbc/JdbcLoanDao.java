package ru.dudarev.jdbc.patterns.dao.jdbc;

import ru.dudarev.jdbc.patterns.dao.LoanDao;
import ru.dudarev.jdbc.patterns.exception.DataAccessException;
import ru.dudarev.jdbc.patterns.model.BookLoan;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class JdbcLoanDao implements LoanDao {

    private static final Logger LOGGER = Logger.getLogger(JdbcLoanDao.class.getName());

    private static final String SELECT_COLUMNS = """
            SELECT id, book_id, reader_id, loan_date,
                   due_date, return_date, status
            FROM book_loans
            """;

    private final DataSource dataSource;

    public JdbcLoanDao(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Optional<BookLoan> findById(int id) {
        String sql = SELECT_COLUMNS + " WHERE id = ?";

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
            throw handleException("Ошибка поиска выдачи по ID: " + id, e);
        }
    }

    @Override
    public List<BookLoan> findAll() {
        String sql = SELECT_COLUMNS + " ORDER BY id";
        List<BookLoan> loans = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                loans.add(mapRow(resultSet));
            }

            return loans;

        } catch (SQLException e) {
            throw handleException("Ошибка получения списка выдач", e);
        }
    }

    @Override
    public List<BookLoan> findActiveByReaderId(int readerId) {
        String sql = SELECT_COLUMNS + " WHERE reader_id = ? AND status = 'BORROWED' ORDER BY id";

        return findByParameter(sql, readerId);
    }

    @Override
    public List<BookLoan> findActiveByBookId(int bookId) {
        String sql = SELECT_COLUMNS + " WHERE book_id = ? AND status = 'BORROWED' ORDER BY id";

        return findByParameter(sql, bookId);
    }

    @Override
    public List<BookLoan> findOverdueLoans() {
        String sql = SELECT_COLUMNS + """
                 WHERE status = 'BORROWED'
                   AND due_date < CURRENT_DATE
                 ORDER BY due_date
                """;

        List<BookLoan> loans = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                loans.add(mapRow(resultSet));
            }

            return loans;

        } catch (SQLException e) {
            throw handleException("Ошибка поиска просроченных выдач", e);
        }
    }

    @Override
    public int save(int bookId, int readerId, LocalDate dueDate) {
        String sql = """
                INSERT INTO book_loans (
                    book_id, reader_id, loan_date, due_date, status
                )
                VALUES (?, ?, ?, ?, 'BORROWED')
                """;

        try (Connection connection = dataSource.getConnection()) {
            return save(connection, bookId, readerId, dueDate);
        } catch (SQLException e) {
            throw handleException("Ошибка создания выдачи", e);
        }
    }

    @Override
    public boolean returnLoan(int loanId) {
        String sql = """
                UPDATE book_loans
                SET status = 'RETURNED',
                    return_date = CURRENT_DATE
                WHERE id = ? AND status = 'BORROWED'
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, loanId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw handleException("Ошибка возврата выдачи с ID: " + loanId, e);
        }
    }

    @Override
    public int countActiveByReaderId(int readerId) {
        String sql = """
                SELECT COUNT(*)
                FROM book_loans
                WHERE reader_id = ? AND status = 'BORROWED'
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, readerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }

        } catch (SQLException e) {
            throw handleException("Ошибка подсчёта активных выдач читателя: " + readerId, e);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = """
                DELETE FROM book_loans
                WHERE id = ? AND status = 'RETURNED'
                """;

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw handleException("Ошибка удаления выдачи с ID: " + id, e);
        }
    }

    @Override
    public Optional<BookLoan> findByIdForUpdate(Connection connection, int id) throws SQLException {

        String sql = SELECT_COLUMNS + " WHERE id = ? FOR UPDATE";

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
    public int save(
            Connection connection,
            int bookId,
            int readerId,
            LocalDate dueDate
    ) throws SQLException {

        String sql = """
                INSERT INTO book_loans (
                    book_id, reader_id, loan_date, due_date, status
                )
                VALUES (?, ?, CURRENT_DATE, ?, 'BORROWED')
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, bookId);
            statement.setInt(2, readerId);
            statement.setDate(3, Date.valueOf(dueDate));

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Не удалось создать выдачу");
            }

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }

                throw new SQLException("Не удалось получить ID выдачи");
            }
        }
    }

    @Override
    public boolean returnLoan(Connection connection, int loanId)
            throws SQLException {

        String sql = """
                UPDATE book_loans
                SET status = 'RETURNED',
                    return_date = CURRENT_DATE
                WHERE id = ? AND status = 'BORROWED'
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, loanId);

            return statement.executeUpdate() > 0;
        }
    }

    private List<BookLoan> findByParameter(String sql, int parameter) {
        List<BookLoan> loans = new ArrayList<>();

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, parameter);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    loans.add(mapRow(resultSet));
                }
            }

            return loans;

        } catch (SQLException e) {
            throw handleException("Ошибка поиска выдач", e);
        }
    }

    private BookLoan mapRow(ResultSet resultSet) throws SQLException {
        Date loanDate = resultSet.getDate("loan_date");
        Date dueDate = resultSet.getDate("due_date");
        Date returnDate = resultSet.getDate("return_date");

        return new BookLoan(
                resultSet.getInt("id"),
                resultSet.getInt("book_id"),
                resultSet.getInt("reader_id"),
                loanDate == null ? null : loanDate.toLocalDate(),
                dueDate == null ? null : dueDate.toLocalDate(),
                returnDate == null ? null : returnDate.toLocalDate(),
                resultSet.getString("status")
        );
    }

    private DataAccessException handleException(String message, SQLException exception) {
        LOGGER.log(Level.SEVERE, message, exception);
        return new DataAccessException(message, exception);
    }
}
