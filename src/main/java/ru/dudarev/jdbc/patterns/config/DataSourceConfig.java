package ru.dudarev.jdbc.patterns.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DataSourceConfig implements AutoCloseable {

    private final HikariDataSource dataSource;

    public DataSourceConfig() {
        HikariConfig config = new HikariConfig();

        config.setJdbcUrl(
                System.getenv().getOrDefault("DB_URL", "jdbc:postgresql://localhost:5433/library_db"));

        config.setUsername(System.getenv().getOrDefault("DB_USER", "postgres"));

        config.setPassword(System.getenv().getOrDefault("DB_PASSWORD", "postgres"));

        config.setDriverClassName("org.postgresql.Driver");

        config.setPoolName("PatternsLibraryPool");
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);

        config.setConnectionTimeout(30_000);
        config.setValidationTimeout(5_000);
        config.setIdleTimeout(600_000);
        config.setMaxLifetime(1_800_000);

        config.setAutoCommit(true);

        this.dataSource = new HikariDataSource(config);
    }

    public HikariDataSource getDataSource() {
        return dataSource;
    }

    @Override
    public void close() {
        dataSource.close();
    }
}
