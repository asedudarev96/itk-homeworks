package ru.dudarev.jdbc;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import ru.dudarev.jdbc.config.DatabaseConnection;
import ru.dudarev.jdbc.model.Book;
import ru.dudarev.jdbc.model.Genre;
import ru.dudarev.jdbc.model.Page;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


public class DataBatchProcessor {

    private static final int BATCH_SIZE = 500;

    private static final CSVFormat CSV_FORMAT = CSVFormat.DEFAULT.builder()
            .setHeader()
            .setSkipHeaderRecord(true)
            .setIgnoreEmptyLines(true)
            .get();

    private static final String INSERT_BOOK_SQL = """
            INSERT INTO books (
                isbn, title, author, genre, publication_year,
                description, available_copies, total_copies
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String SELECT_BOOKS_SQL = """
            SELECT id, isbn, title, author, genre, publication_year,
                   description, available_copies, total_copies
            FROM books
            ORDER BY id
            LIMIT ? OFFSET ?
            """;

    private static final String COUNT_BOOKS_SQL =
            "SELECT COUNT(*) FROM books";

    private static final String EXPORT_BOOKS_SQL = """
            SELECT id, isbn, title, author, genre, publication_year,
                   description, available_copies, total_copies
            FROM books
            ORDER BY id
            """;

    public int importBooks(Path csvPath) throws IOException, SQLException {
        Objects.requireNonNull(csvPath, "Путь к CSV не может быть null");

        int importedCount = 0;
        int batchCount = 0;

        try (BufferedReader reader = Files.newBufferedReader(csvPath, StandardCharsets.UTF_8);
             CSVParser parser = CSV_FORMAT.parse(reader);
             Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_BOOK_SQL)) {

            validateHeaders(parser);

            connection.setAutoCommit(false);

            try {
                for (CSVRecord record : parser) {
                    Book book = parseBook(record);

                    setBookParameters(statement, book);
                    statement.addBatch();

                    batchCount++;

                    if (batchCount == BATCH_SIZE) {
                        importedCount += executeBatch(statement);
                        batchCount = 0;
                    }
                }

                if (batchCount > 0) {
                    importedCount += executeBatch(statement);
                }

                connection.commit();

            } catch (Exception exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }

                if (exception instanceof IOException ioException) {
                    throw ioException;
                }

                if (exception instanceof SQLException sqlException) {
                    throw sqlException;
                }

                if (exception instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                }

                throw new IOException("Ошибка импорта CSV", exception);
            }
        }

        return importedCount;
    }

    public Page<Book> getBooksPage(int pageNumber, int pageSize)
            throws SQLException {

        if (pageNumber < 0) {
            throw new IllegalArgumentException("Номер страницы не может быть отрицательным");
        }

        if (pageSize <= 0) {
            throw new IllegalArgumentException("Размер страницы должен быть больше нуля");
        }

        long offset = (long) pageNumber * pageSize;

        if (offset > Integer.MAX_VALUE) {
            throw new IllegalArgumentException("Слишком большой номер страницы");
        }

        List<Book> books = new ArrayList<>();
        long totalElements;

        try (Connection connection = DatabaseConnection.getConnection()) {

            try (PreparedStatement countStatement = connection.prepareStatement(COUNT_BOOKS_SQL);
                 ResultSet countResult = countStatement.executeQuery()) {

                countResult.next();
                totalElements = countResult.getLong(1);
            }

            try (PreparedStatement statement = connection.prepareStatement(SELECT_BOOKS_SQL)) {

                statement.setInt(1, pageSize);
                statement.setLong(2, offset);

                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        books.add(mapRow(resultSet));
                    }
                }
            }
        }

        int totalPages = (int) Math.ceil((double) totalElements / pageSize);

        return new Page<>(books, pageNumber, pageSize, totalElements, totalPages);
    }

    public long exportBooks(Path csvPath) throws IOException, SQLException {
        Objects.requireNonNull(csvPath, "Путь к CSV не может быть null");

        long exportedCount = 0;

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try (PreparedStatement statement = connection.prepareStatement(EXPORT_BOOKS_SQL,
                    ResultSet.TYPE_FORWARD_ONLY, ResultSet.CONCUR_READ_ONLY);
                 BufferedWriter writer = Files.newBufferedWriter(csvPath, StandardCharsets.UTF_8)) {

                statement.setFetchSize(500);

                try (ResultSet resultSet = statement.executeQuery();
                     CSVPrinter printer = new CSVPrinter(
                             writer,
                             CSVFormat.DEFAULT.builder()
                                     .setHeader(
                                             "id",
                                             "isbn",
                                             "title",
                                             "author",
                                             "genre",
                                             "publication_year",
                                             "description",
                                             "available_copies",
                                             "total_copies"
                                     )
                                     .get()
                     )) {

                    while (resultSet.next()) {
                        printer.printRecord(
                                resultSet.getInt("id"),
                                resultSet.getString("isbn"),
                                resultSet.getString("title"),
                                resultSet.getString("author"),
                                resultSet.getString("genre"),
                                resultSet.getInt("publication_year"),
                                resultSet.getString("description"),
                                resultSet.getInt("available_copies"),
                                resultSet.getInt("total_copies")
                        );

                        exportedCount++;
                    }
                }

                connection.commit();

            } catch (SQLException | IOException exception) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(rollbackException);
                }

                throw exception;
            }
        }

        return exportedCount;
    }

    private void validateHeaders(CSVParser parser) throws IOException {
        List<String> requiredHeaders = List.of(
                "isbn",
                "title",
                "author",
                "genre",
                "publication_year",
                "description",
                "available_copies",
                "total_copies"
        );

        List<String> actualHeaders = parser.getHeaderNames();

        if (!actualHeaders.containsAll(requiredHeaders)) {
            throw new IOException("CSV должен содержать заголовки: " + requiredHeaders);
        }

        if (actualHeaders.size() != requiredHeaders.size()) {
            throw new IOException("CSV содержит лишние или повторяющиеся заголовки");
        }
    }

    private Book parseBook(CSVRecord record) throws IOException {
        try {
            String isbn = record.get("isbn").trim();
            String title = record.get("title").trim();
            String author = record.get("author").trim();
            String genreValue = record.get("genre").trim();

            if (isbn.isEmpty() || title.isEmpty() || author.isEmpty()) {
                throw new IllegalArgumentException("ISBN, название и автор обязательны");
            }

            if (isbn.length() > 20) {
                throw new IllegalArgumentException("ISBN не должен превышать 20 символов");
            }

            Genre genre = Genre.valueOf(genreValue.toUpperCase());

            int publicationYear = Integer.parseInt(record.get("publication_year").trim());

            String description = record.get("description");

            int availableCopies = Integer.parseInt(record.get("available_copies").trim());

            int totalCopies = Integer.parseInt(record.get("total_copies").trim());

            if (publicationYear < 0 || availableCopies < 0 || totalCopies < 0) {
                throw new IllegalArgumentException("Числовые значения не могут быть отрицательными");
            }

            if (availableCopies > totalCopies) {
                throw new IllegalArgumentException("Доступное количество не может превышать общее");
            }

            return new Book(
                    0,
                    isbn,
                    title,
                    author,
                    genre,
                    publicationYear,
                    description,
                    availableCopies,
                    totalCopies
            );

        } catch (IllegalArgumentException exception) {
            throw new IOException(
                    "Некорректная запись CSV, номер строки: "
                            + record.getRecordNumber()
                            + ". Причина: "
                            + exception.getMessage(),
                    exception
            );
        }
    }

    private void setBookParameters(PreparedStatement statement, Book book) throws SQLException {

        statement.setString(1, book.getIsbn());
        statement.setString(2, book.getTitle());
        statement.setString(3, book.getAuthor());
        statement.setString(4, book.getGenre().name());
        statement.setInt(5, book.getPublicationYear());
        statement.setString(6, book.getDescription());
        statement.setInt(7, book.getAvailableCopies());
        statement.setInt(8, book.getTotalCopies());
    }


    private int executeBatch(PreparedStatement statement) throws SQLException {

        int[] results = statement.executeBatch();
        statement.clearBatch();

        int count = 0;

        for (int result : results) {
            if (result == Statement.EXECUTE_FAILED) {
                throw new SQLException("Ошибка выполнения пакетной вставки");
            }

            if (result == Statement.SUCCESS_NO_INFO) {
                count++;
            } else if (result > 0) {
                count += result;
            }
        }

        return count;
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
