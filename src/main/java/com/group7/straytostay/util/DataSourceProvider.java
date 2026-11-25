package com.group7.straytostay.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Singleton HikariCP connection pool provider for PostgreSQL 16.
 * Reads connection settings from environment variables (ideal for Docker) with local defaults.
 */
public final class DataSourceProvider {

    // Eagerly initialized singleton instance
    private static final DataSourceProvider INSTANCE = new DataSourceProvider();

    private final HikariDataSource dataSource;

    /**
     * Private constructor configures HikariCP using environment variables or defaults.
     */
    private DataSourceProvider() {
        HikariConfig config = new HikariConfig();

        // Read DB settings from Docker/environment variables, falling back to local dev values
        String jdbcUrl = getEnvOrDefault("DB_URL", "jdbc:postgresql://localhost:5432/straytostay");
        String username = getEnvOrDefault("DB_USER", "straytostay");
        String password = getEnvOrDefault("DB_PASSWORD", "straytostay");

        config.setDriverClassName("org.postgresql.Driver");
        config.setJdbcUrl(jdbcUrl);
        config.setUsername(username);
        config.setPassword(password);

        // Connection pool tuning for Tomcat servlet concurrency
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
        config.setConnectionTimeout(5000);
        config.setIdleTimeout(300000);
        config.setPoolName("StrayToStayPool");

        this.dataSource = new HikariDataSource(config);
    }

    /**
     * Returns the singleton DataSourceProvider instance.
     */
    public static DataSourceProvider getInstance() {
        return INSTANCE;
    }

    /**
     * Borrows an active JDBC Connection from the HikariCP pool.
     */
    public static Connection getConnection() throws SQLException {
        return INSTANCE.dataSource.getConnection();
    }

    /**
     * Closes the HikariCP pool cleanly when Tomcat shuts down (called by AppContextListener).
     */
    public static void shutdown() {
        if (INSTANCE.dataSource != null && !INSTANCE.dataSource.isClosed()) {
            INSTANCE.dataSource.close();
        }
    }

    /**
     * Helper to read an environment variable or return a fallback default if unset/blank.
     */
    private static String getEnvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value != null && !value.isBlank()) ? value : defaultValue;
    }
}
