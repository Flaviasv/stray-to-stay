package com.group7.straytostay.service;

/**
 * Runtime exception thrown by the Service layer when business validation
 * or authorization checks fail (e.g., invalid input or non-owner editing a pet).
 */
public class ServiceException extends RuntimeException {

    private final int statusCode;

    public ServiceException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    /**
     * HTTP status code hint (e.g., 400 Bad Request, 403 Forbidden, 404 Not Found).
     */
    public int getStatusCode() {
        return statusCode;
    }
}
