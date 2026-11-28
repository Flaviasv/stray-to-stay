package com.group7.straytostay.model;

import java.time.OffsetDateTime;
import java.util.Objects;

/**
 * Immutable domain model representing metadata for an uploaded pet photo in 'pet_photos'.
 */
public final class PetPhoto {

    private final Long id;
    private final long petId;
    private final String storedName;
    private final String contentType;
    private final long sizeBytes;
    private final boolean primary;
    private final OffsetDateTime uploadedAt;

    /**
     * Constructs an immutable PetPhoto instance.
     */
    public PetPhoto(Long id, long petId, String storedName, String contentType,
                    long sizeBytes, boolean primary, OffsetDateTime uploadedAt) {
        this.id = id;
        this.petId = petId;
        this.storedName = Objects.requireNonNull(storedName, "storedName is required");
        this.contentType = Objects.requireNonNull(contentType, "contentType is required");
        this.sizeBytes = sizeBytes;
        this.primary = primary;
        this.uploadedAt = uploadedAt;
    }

    // --- Getters ---

    public Long getId() {
        return id;
    }

    public long getPetId() {
        return petId;
    }

    public String getStoredName() {
        return storedName;
    }

    public String getContentType() {
        return contentType;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public boolean isPrimary() {
        return primary;
    }

    public OffsetDateTime getUploadedAt() {
        return uploadedAt;
    }
}
