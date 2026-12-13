package ru.dudarev.jdbc.service;

import ru.dudarev.jdbc.config.DatabaseConnection;
import ru.dudarev.jdbc.model.Book;
import ru.dudarev.jdbc.model.Genre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AdvancedLibraryService {

    private static final String BOOK_COLUMNS = """
            id, isbn, title, author, genre, publication_year,
            description, available_copies, total_copies
            """;


    public record AuthorPopularity(String author, long loanCount) {
    }

    public record LoanNotification(
            int loanId,
            String readerName,
            String readerEmail,
            String bookTitle,
            LocalDate dueDate,
            long overdueDays
    ) {
        public String getMessage() {
            return "Здравствуйте, " + readerName
                    + "! Книга \"" + bookTitle
                    + "\" должна была быть возвращена "
                    + dueDate + ". Просрочка: "
                    + overdueDays + " дн.";
        }
    }


    public List<Book> searchBooks(String searchQuery, int limit)
            throws SQLException {

        if (searchQuery == null || searchQuery.isBlank()) {
            throw new IllegalArgumentException("Поисковый запрос не должен быть пустым");
        }

        if (limit <= 0) {
            throw new IllegalArgumentException("Лимит должен быть больше нуля");
        }

        String sql = """
                SELECT %s
                FROM books
                WHERE search_vector @@ plainto_tsquery('russian', ?)
                ORDER BY ts_rank(
                    search_vector,
                    plainto_tsquery('russian', ?)
                ) DESC
                LIMIT ?
                """.formatted(BOOK_COLUMNS);

        List<Book> books = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, searchQuery);
            statement.setString(2, searchQuery);
            statement.setInt(3, limit);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    books.add(mapBook(resultSet));
                }
            }
        }

        return books;
    }

    public List<LoanNotification> findOverdueLoans()
            throws SQLException {

        String sql = """
                SELECT
                    bl.id AS loan_id,
                    r.name AS reader_name,
                    r.email AS reader_email,
                    b.title AS book_title,
                    bl.due_date,
                    CURRENT_DATE - bl.due_date AS overdue_days
                FROM book_loans bl
                JOIN readers r ON r.id = bl.reader_id
                JOIN books b ON b.id = bl.book_id
                WHERE bl.status = 'BORROWED'
                  AND bl.due_date < CURRENT_DATE
                ORDER BY bl.due_date
                """;

        List<LoanNotification> notifications = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                notifications.add(new LoanNotification(
                        resultSet.getInt("loan_id"),
                        resultSet.getString("reader_name"),
                        resultSet.getString("reader_email"),
                        resultSet.getString("book_title"),
                        resultSet.getDate("due_date").toLocalDate(),
                        resultSet.getLong("overdue_days")
                ));
            }
        }

        return notifications;
    }

    public List<AuthorPopularity> getAuthorPopularity(int limit) throws SQLException {

        if (limit <= 0) {
            throw new IllegalArgumentException("Лимит должен быть больше нуля");
        }

        String sql = """
                SELECT
                    b.author,
                    COUNT(bl.id) AS loan_count
                FROM books b
                JOIN book_loans bl ON bl.book_id = b.id
                GROUP BY b.author
                ORDER BY loan_count DESC, b.author
                LIMIT ?
                """;

        List<AuthorPopularity> popularity = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, limit);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    popularity.add(new AuthorPopularity(resultSet.getString("author"),
                            resultSet.getLong("loan_count")));
                }
            }
        }

        return popularity;
    }

    public List<LoanNotification> generateNotifications()
            throws SQLException {

        return findOverdueLoans();
    }

    private Book mapBook(ResultSet resultSet) throws SQLException {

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
