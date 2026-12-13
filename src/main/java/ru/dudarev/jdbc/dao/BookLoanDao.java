package ru.dudarev.jdbc.dao;

import ru.dudarev.jdbc.config.DatabaseConnection;
import ru.dudarev.jdbc.model.BookLoan;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.sql.Connection;

public class BookLoanDao {

    private static final String SELECT_COLUMNS = """
            SELECT id, book_id, reader_id, loan_date,
                   due_date, return_date, status
            FROM book_loans
            """;

    public Optional<BookLoan> findById(int id) throws SQLException {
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

    public List<BookLoan> findAll() throws SQLException {
        String sql = SELECT_COLUMNS + " ORDER BY id";

        List<BookLoan> loans = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                loans.add(mapRow(resultSet));
            }
        }

        return loans;
    }


    public List<BookLoan> findActiveByReaderId(int readerId) throws SQLException {
        String sql = SELECT_COLUMNS + """
                 WHERE reader_id = ?
                   AND status = 'BORROWED'
                 ORDER BY due_date
                """;

        return executeListQuery(sql, readerId);
    }

    public List<BookLoan> findActiveByBookId(int bookId) throws SQLException {
        String sql = SELECT_COLUMNS + """
                 WHERE book_id = ?
                   AND status = 'BORROWED'
                 ORDER BY loan_date
                """;

        return executeListQuery(sql, bookId);
    }

    public List<BookLoan> findOverdueLoans() throws SQLException {
        String sql = SELECT_COLUMNS + """
                 WHERE status = 'BORROWED'
                   AND due_date < CURRENT_DATE
                 ORDER BY due_date
                """;

        List<BookLoan> loans = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                loans.add(mapRow(resultSet));
            }
        }

        return loans;
    }

    public int save(int bookId, int readerId, LocalDate dueDate) throws SQLException {
        String sql = """
                INSERT INTO book_loans (
                    book_id, reader_id, loan_date, due_date, status
                )
                VALUES (?, ?, CURRENT_DATE, ?, 'BORROWED')
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, bookId);
            statement.setInt(2, readerId);
            statement.setDate(3, Date.valueOf(dueDate));

            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }

        throw new SQLException("Не удалось получить ID выдачи");
    }

    public boolean returnLoan(int loanId) throws SQLException {
        String sql = """
                UPDATE book_loans
                SET status = 'RETURNED',
                    return_date = CURRENT_DATE
                WHERE id = ?
                  AND status = 'BORROWED'
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, loanId);

            return statement.executeUpdate() > 0;
        }
    }

    public int countActiveByReaderId(int readerId) throws SQLException {
        String sql = """
                SELECT COUNT(*)
                FROM book_loans
                WHERE reader_id = ?
                  AND status = 'BORROWED'
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, readerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getInt(1);
            }
        }
    }

    private List<BookLoan> executeListQuery(String sql, int id) throws SQLException {
        List<BookLoan> loans = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    loans.add(mapRow(resultSet));
                }
            }
        }

        return loans;
    }

    public int save(Connection connection, int bookId, int readerId, LocalDate dueDate) throws SQLException {

        String sql = """
            INSERT INTO book_loans (
                book_id, reader_id, loan_date, due_date, status
            )
            VALUES (?, ?, CURRENT_DATE, ?, 'BORROWED')
            """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setInt(1, bookId);
            statement.setInt(2, readerId);
            statement.setDate(3, Date.valueOf(dueDate));

            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }

        throw new SQLException("Не удалось получить ID выдачи");
    }
    public Optional<BookLoan> findByIdForUpdate(Connection connection, int loanId) throws SQLException {

        String sql = SELECT_COLUMNS + " WHERE id = ? FOR UPDATE";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, loanId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }
        }

        return Optional.empty();
    }

    public boolean returnLoan(Connection connection, int loanId) throws SQLException {

        String sql = """
            UPDATE book_loans
            SET status = 'RETURNED',
                return_date = CURRENT_DATE
            WHERE id = ?
              AND status = 'BORROWED'
            """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, loanId);

            return statement.executeUpdate() > 0;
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
}
