package com.group7.straytostay.model;

/**
 * Workflow status of an inquiry matching the CHECK constraint in the inquiries
 * table.
 */
public enum InquiryStatus {
    NEW,
    READ,
    REPLIED,
    APPROVED,
    DENIED,
    CLOSED;

    public boolean isOutcome() {
        return this == APPROVED || this == DENIED;
    }
}
