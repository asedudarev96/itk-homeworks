package ru.dudarev.jdbc.service;

import ru.dudarev.jdbc.config.DatabaseConnection;
import ru.dudarev.jdbc.model.Genre;
import ru.dudarev.jdbc.model.GenreStatistics;
import ru.dudarev.jdbc.model.MonthlyReport;
import ru.dudarev.jdbc.model.ReaderActivity;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class LibraryReportingService {

    public MonthlyReport getMonthlyReport(YearMonth month) throws SQLException {
        Objects.requireNonNull(month, "Месяц не должен быть null");

        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.plusMonths(1).atDay(1);

        String sql = """
                SELECT
                    (
                        SELECT COUNT(*)
                        FROM book_loans
                        WHERE loan_date >= ?
                          AND loan_date < ?
                    ) AS books_issued,
                    (
                        SELECT COUNT(*)
                        FROM book_loans
                        WHERE return_date >= ?
                          AND return_date < ?
                    ) AS books_returned
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDate(1, Date.valueOf(startDate));
            statement.setDate(2, Date.valueOf(endDate));
            statement.setDate(3, Date.valueOf(startDate));
            statement.setDate(4, Date.valueOf(endDate));

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new MonthlyReport(month, resultSet.getLong("books_issued"),
                            resultSet.getLong("books_returned"));
                }
            }
        }

        throw new SQLException("Не удалось сформировать ежемесячный отчёт");
    }

    public List<GenreStatistics> getGenreStatistics() throws SQLException {
        String sql = """
                SELECT
                    genre,
                    COUNT(*) AS book_count,
                    COALESCE(SUM(total_copies), 0) AS total_copies,
                    COALESCE(SUM(available_copies), 0) AS available_copies
                FROM books
                GROUP BY genre
                ORDER BY genre
                """;

        List<GenreStatistics> statistics = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Genre genre = Genre.valueOf(resultSet.getString("genre"));

                statistics.add(new GenreStatistics(genre, resultSet.getLong("book_count"),
                        resultSet.getLong("total_copies"), resultSet.getLong("available_copies")));
            }
        }

        return statistics;
    }

    public List<ReaderActivity> getReaderActivity() throws SQLException {
        String sql = """
                SELECT
                    r.id AS reader_id,
                    r.name AS reader_name,
                    r.email AS reader_email,
                    COUNT(bl.id) AS total_loans,
                    COUNT(bl.id) FILTER (
                        WHERE bl.status = 'RETURNED'
                    ) AS returned_loans,
                    COUNT(bl.id) FILTER (
                        WHERE bl.status = 'BORROWED'
                    ) AS active_loans
                FROM readers r
                LEFT JOIN book_loans bl ON bl.reader_id = r.id
                GROUP BY r.id, r.name, r.email
                ORDER BY total_loans DESC, r.name
                """;

        List<ReaderActivity> activities = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                activities.add(new ReaderActivity(
                        resultSet.getInt("reader_id"),
                        resultSet.getString("reader_name"),
                        resultSet.getString("reader_email"),
                        resultSet.getLong("total_loans"),
                        resultSet.getLong("returned_loans"),
                        resultSet.getLong("active_loans")
                ));
            }
        }

        return activities;
    }
}
