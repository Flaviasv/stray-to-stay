package com.group7.straytostay.model;

import java.time.Instant;

public final class Review {

    private final Long id;
    private final long shelterId;
    private final long userId;
    private final int rating;
    private final String comment;
    private final Instant createdAt;

    public Review(Long id, long shelterId, long userId, int rating, String comment, Instant createdAt) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("rating must be between 1 and 5");
        }
        this.id = id;
        this.shelterId = shelterId;
        this.userId = userId;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public long getShelterId() { return shelterId; }
    public long getUserId() { return userId; }
    public int getRating() { return rating; }
    public String getComment() { return comment; }
    public Instant getCreatedAt() { return createdAt; }
}
