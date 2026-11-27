package com.group7.straytostay.dao;

/**
 * Unchecked runtime exception wrapping SQLExceptions thrown in the persistence layer.
 * Carries the PostgreSQL SQLState so upper layers can detect constraint violations (e.g., 23505).
 */
public class DaoException extends RuntimeException {

    private final String sqlState;

    public DaoException(String message, Throwable cause) {
        super(message, cause);
        this.sqlState = null;
    }

    public DaoException(String message, String sqlState, Throwable cause) {
        super(message, cause);
        this.sqlState = sqlState;
    }

    /**
     * Returns the 5-character SQLState code (e.g., "23505" for unique_violation), or null.
     */
    public String getSqlState() {
        return sqlState;
    }

    /**
     * Convenience check for PostgreSQL unique constraint violations (SQLState 23505).
     */
    public boolean isUniqueViolation() {
        return "23505".equals(sqlState);
    }
}
