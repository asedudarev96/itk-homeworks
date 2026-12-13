package ru.dudarev.transactions;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class LibraryManager {

    private static final Logger LOGGER = Logger.getLogger(LibraryManager.class.getName());

    @FunctionalInterface
    private interface TransactionOperation<T> {
        T execute(Connection connection) throws SQLException;
    }

    private <T> T executeTransaction(TransactionOperation<T> operation) {

        try (Connection connection = DatabaseConnection.getConnection()) {

            boolean originalAutoCommit = connection.getAutoCommit();

            Throwable transactionFailure = null;

            try {

                try {
                    connection.setAutoCommit(false);

                    T result = operation.execute(connection);

                    connection.commit();

                    return result;

                } catch (SQLException | RuntimeException exception) {

                    transactionFailure = exception;

                    try {
                        connection.rollback();
                    } catch (SQLException rollbackException) {
                        exception.addSuppressed(rollbackException);
                    }

                    throw exception;
                }

            } finally {

                try {
                    if (connection.getAutoCommit() != originalAutoCommit) {
                        connection.setAutoCommit(originalAutoCommit);
                    }
                } catch (SQLException restoreException) {

                    if (transactionFailure != null) {
                        transactionFailure.addSuppressed(restoreException);
                    } else {
                        throw restoreException;
                    }
                }
            }

        } catch (SQLException exception) {

            LOGGER.log(Level.SEVERE, "Ошибка при выполнении транзакции", exception);

            throw new LibraryDatabaseException("Не удалось выполнить операцию с базой данных", exception);
        }
    }

    private boolean bookExists(Connection connection, int bookId) throws SQLException {

        String sql = "SELECT 1 FROM books WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, bookId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    private boolean readerExists(Connection connection, int readerId) throws SQLException {

        String sql = "SELECT 1 FROM readers WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, readerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }

    public boolean borrowBook(int bookId, int readerId) {

        if (bookId <= 0 || readerId <= 0) {LOGGER.warning("Некорректные идентификаторы книги или читателя");
            return false;
        }

        return executeTransaction(connection -> {

            if (!bookExists(connection, bookId)) {
                LOGGER.warning("Книга с ID " + bookId + " не найдена");
                return false;
            }

            if (!readerExists(connection, readerId)) {
                LOGGER.warning("Читатель с ID " + readerId + " не найден");
                return false;
            }

            String updateBookSql = """
                    UPDATE books
                    SET available_copies = available_copies - 1
                    WHERE id = ? AND available_copies > 0
                    """;

            try (PreparedStatement statement = connection.prepareStatement(updateBookSql)) {

                statement.setInt(1, bookId);

                int updatedRows = statement.executeUpdate();

                if (updatedRows != 1) {
                    LOGGER.warning("Нет доступных экземпляров книги с ID " + bookId);
                    return false;
                }
            }

            String insertLoanSql = """
                    INSERT INTO book_loans (book_id, reader_id, status)
                    VALUES (?, ?, 'BORROWED')
                    """;

            try (PreparedStatement statement = connection.prepareStatement(insertLoanSql, Statement.RETURN_GENERATED_KEYS)) {

                statement.setInt(1, bookId);
                statement.setInt(2, readerId);

                int insertedRows = statement.executeUpdate();

                if (insertedRows != 1) {
                    throw new SQLException("Не удалось создать запись о выдаче книги");
                }
            }

            LOGGER.info("Книга с ID " + bookId + " выдана читателю с ID " + readerId);

            return true;
        });
    }

    public boolean returnBook(int loanId) {

        if (loanId <= 0) {
            LOGGER.warning("Некорректный ID выдачи: " + loanId);
            return false;
        }

        return executeTransaction(connection -> {

            int bookId;

            String findLoanSql = """
                    SELECT book_id
                    FROM book_loans
                    WHERE id = ? AND status = 'BORROWED'
                    FOR UPDATE
                    """;

            try (PreparedStatement statement = connection.prepareStatement(findLoanSql)) {

                statement.setInt(1, loanId);

                try (ResultSet resultSet = statement.executeQuery()) {

                    if (!resultSet.next()) {
                        LOGGER.warning("Активная выдача с ID " + loanId + " не найдена");
                        return false;
                    }

                    bookId = resultSet.getInt("book_id");
                }
            }

            String updateBookSql = """
                    UPDATE books
                    SET available_copies = available_copies + 1
                    WHERE id = ?
                      AND available_copies < total_copies
                    """;

            try (PreparedStatement statement = connection.prepareStatement(updateBookSql)) {

                statement.setInt(1, bookId);

                int updatedRows = statement.executeUpdate();

                if (updatedRows != 1) {
                    throw new SQLException("Не удалось обновить количество экземпляров книги");
                }
            }

            String updateLoanSql = """
                    UPDATE book_loans
                    SET return_date = CURRENT_DATE,
                        status = 'RETURNED'
                    WHERE id = ? AND status = 'BORROWED'
                    """;

            try (PreparedStatement statement = connection.prepareStatement(updateLoanSql)) {

                statement.setInt(1, loanId);

                int updatedRows = statement.executeUpdate();

                if (updatedRows != 1) {
                    throw new SQLException("Не удалось обновить статус выдачи");
                }
            }

            LOGGER.info("Выдача с ID " + loanId + " успешно возвращена");

            return true;
        });
    }

    public List<BookLoan> getActiveLoans() {

        String sql = """
                SELECT
                    bl.id,
                    bl.book_id,
                    bl.reader_id,
                    bl.loan_date,
                    bl.return_date,
                    bl.status,
                    b.title AS book_title,
                    r.name AS reader_name
                FROM book_loans bl
                JOIN books b ON bl.book_id = b.id
                JOIN readers r ON bl.reader_id = r.id
                WHERE bl.status = 'BORROWED'
                ORDER BY bl.loan_date, bl.id
                """;

        List<BookLoan> loans = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {

                java.sql.Date loanDate = resultSet.getDate("loan_date");

                java.sql.Date returnDate = resultSet.getDate("return_date");

                BookLoan loan = new BookLoan(
                        resultSet.getInt("id"),
                        resultSet.getInt("book_id"),
                        resultSet.getInt("reader_id"),
                        loanDate != null ? loanDate.toLocalDate() : null,
                        returnDate != null ? returnDate.toLocalDate() : null,
                        resultSet.getString("status"),
                        resultSet.getString("book_title"),
                        resultSet.getString("reader_name")
                );

                loans.add(loan);
            }

        } catch (SQLException exception) {

            LOGGER.log(Level.SEVERE, "Ошибка при получении активных выдач", exception);

            throw new LibraryDatabaseException("Не удалось получить список активных выдач", exception);
        }

        return loans;
    }

    public int getAvailableCopies(int bookId) {

        String sql = """
                SELECT available_copies
                FROM books
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, bookId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {
                    return resultSet.getInt("available_copies");
                }

                return -1;
            }

        } catch (SQLException exception) {

            LOGGER.log(Level.SEVERE, "Ошибка при получении количества экземпляров", exception);

            throw new LibraryDatabaseException("Не удалось получить количество экземпляров", exception);
        }
    }

    public int getLatestLoanId() {

        String sql = """
                SELECT MAX(id)
                FROM book_loans
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }

            return 0;

        } catch (SQLException exception) {

            LOGGER.log(Level.SEVERE, "Ошибка при получении ID выдачи", exception
            );

            throw new LibraryDatabaseException("Не удалось получить ID выдачи", exception);
        }
    }

    public static class LibraryDatabaseException
            extends RuntimeException {

        public LibraryDatabaseException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
