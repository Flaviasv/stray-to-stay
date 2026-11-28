package com.group7.straytostay.model;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Immutable domain model representing an adoption or foster application in 'inquiries'.
 */
public final class Inquiry {

    private final Long id;
    private final long petId;
    private final long userId;
    private final String message;
    private final InquiryType inquiryType;
    private final InquiryStatus status;
    private final OffsetDateTime createdAt;

    /**
     * Constructs an immutable Inquiry instance. Defaults status to NEW if null.
     */
    public Inquiry(Long id, long petId, long userId, String message,
                   InquiryType inquiryType, InquiryStatus status, OffsetDateTime createdAt) {
        this.id = id;
        this.petId = petId;
        this.userId = userId;
        this.message = Objects.requireNonNull(message, "Inquiry message is required");
        this.inquiryType = Objects.requireNonNull(inquiryType, "Inquiry type is required");
        this.status = status != null ? status : InquiryStatus.NEW;
        this.createdAt = createdAt;
    }

    // --- Getters ---

    public Long getId() {
        return id;
    }

    public long getPetId() {
        return petId;
    }

    public long getUserId() {
        return userId;
    }

    public String getMessage() {
        return message;
    }

    public InquiryType getInquiryType() {
        return inquiryType;
    }

    public InquiryStatus getStatus() {
        return status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}
