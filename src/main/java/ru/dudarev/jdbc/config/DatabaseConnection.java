package ru.dudarev.jdbc.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;


public final class DatabaseConnection {

    private static final HikariDataSource DATA_SOURCE = createDataSource();

    private DatabaseConnection() {
    }

    private static HikariDataSource createDataSource() {
        HikariConfig config = new HikariConfig();

        config.setJdbcUrl(System.getenv().getOrDefault("DB_URL",
                "jdbc:postgresql://localhost:5433/library_db"));

        config.setUsername(System.getenv().getOrDefault("DB_USER", "postgres"));

        config.setPassword(System.getenv().getOrDefault("DB_PASSWORD", "postgres"));

        config.setDriverClassName("org.postgresql.Driver");

        config.setPoolName("LibraryHikariPool");
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);

        config.setConnectionTimeout(30_000);
        config.setValidationTimeout(5_000);
        config.setIdleTimeout(600_000);
        config.setMaxLifetime(1_800_000);

        config.setAutoCommit(true);
        config.setInitializationFailTimeout(10_000);

        return new HikariDataSource(config);
    }

    public static Connection getConnection() throws SQLException {
        return DATA_SOURCE.getConnection();
    }

    public static HikariDataSource getDataSource() {
        return DATA_SOURCE;
    }

    public static void close() {
        if (!DATA_SOURCE.isClosed()) {
            DATA_SOURCE.close();
        }
    }
}
