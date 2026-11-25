package com.group7.straytostay.model;

/**
 * Lifecycle status of a pet listing matching the CHECK constraint in the pets table.
 */
public enum PetStatus {
    AVAILABLE,
    PENDING,
    ADOPTED,
    FOSTERED,
    WITHDRAWN
}
