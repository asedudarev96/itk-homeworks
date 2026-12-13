package ru.dudarev.jdbc;

import com.zaxxer.hikari.HikariDataSource;
import com.zaxxer.hikari.HikariPoolMXBean;
import ru.dudarev.jdbc.config.DatabaseConnection;
import ru.dudarev.jdbc.dao.BookDao;
import ru.dudarev.jdbc.model.Book;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class ProductionConfig {

    private static final int MAX_CACHE_SIZE = 1_000;

    private final long cacheTtlNanos;
    private final BookDao bookDao;
    private final Map<Integer, CacheEntry> bookCache = new ConcurrentHashMap<>();

    public ProductionConfig() {
        this(5, TimeUnit.MINUTES);
    }

    public ProductionConfig(long cacheTtl, TimeUnit unit) {
        if (cacheTtl <= 0 || unit == null) {
            throw new IllegalArgumentException("Некорректное время жизни кэша");
        }

        this.cacheTtlNanos = unit.toNanos(cacheTtl);
        this.bookDao = new BookDao();
    }

    public record PoolStatistics(
            int activeConnections,
            int idleConnections,
            int totalConnections,
            int threadsAwaitingConnection
    ) {
    }

    private record CacheEntry(Book book, long expiresAtNanos) {
        private boolean isExpired() {
            return System.nanoTime() - expiresAtNanos >= 0;
        }
    }

    public PoolStatistics getPoolStatistics() {
        HikariDataSource dataSource = DatabaseConnection.getDataSource();
        HikariPoolMXBean pool = dataSource.getHikariPoolMXBean();

        if (pool == null) {
            return new PoolStatistics(0, 0, 0, 0);
        }

        return new PoolStatistics(
                pool.getActiveConnections(),
                pool.getIdleConnections(),
                pool.getTotalConnections(),
                pool.getThreadsAwaitingConnection()
        );
    }

    public Optional<Book> getBookById(int bookId) throws SQLException {
        if (bookId <= 0) {
            throw new IllegalArgumentException("ID книги должен быть положительным");
        }

        CacheEntry cachedEntry = bookCache.get(bookId);

        if (cachedEntry != null) {
            if (!cachedEntry.isExpired()) {
                return Optional.of(cachedEntry.book());
            }

            bookCache.remove(bookId, cachedEntry);
        }

        Optional<Book> book = bookDao.findById(bookId);
        book.ifPresent(this::putBookInCache);

        return book;
    }

    public synchronized void putBookInCache(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Книга не должна быть null");
        }

        removeExpiredEntries();

        if (!bookCache.containsKey(book.getId()) && bookCache.size() >= MAX_CACHE_SIZE) {
            Integer firstKey = bookCache.keySet().stream().findFirst().orElse(null);

            if (firstKey != null) {
                bookCache.remove(firstKey);
            }
        }

        bookCache.put(book.getId(), new CacheEntry(book, System.nanoTime() + cacheTtlNanos));
    }

    public void invalidateBook(int bookId) {
        bookCache.remove(bookId);
    }

    public void clearCache() {
        bookCache.clear();
    }

    public int getCacheSize() {
        removeExpiredEntries();
        return bookCache.size();
    }

    private void removeExpiredEntries() {
        bookCache.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }

    public void ensurePerformanceIndexes() throws SQLException {
        String[] indexStatements = {
                """
                CREATE INDEX IF NOT EXISTS idx_book_loans_reader_id
                ON book_loans(reader_id)
                """,
                """
                CREATE INDEX IF NOT EXISTS idx_book_loans_book_id
                ON book_loans(book_id)
                """
        };

        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {

            for (String sql : indexStatements) {
                statement.execute(sql);
            }
        }
    }

    public List<String> getTableIndexes(String tableName) throws SQLException {
        if (tableName == null || !tableName.matches("[a-zA-Z_][a-zA-Z0-9_]*")) {
            throw new IllegalArgumentException("Некорректное имя таблицы");
        }

        List<String> indexes = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             var resultSet = connection.getMetaData()
                     .getIndexInfo(connection.getCatalog(), null, tableName, false, false)) {

            while (resultSet.next()) {
                String indexName = resultSet.getString("INDEX_NAME");

                if (indexName != null && !indexes.contains(indexName)) {
                    indexes.add(indexName);
                }
            }
        }

        return indexes;
    }
}
