package com.group7.straytostay.dao;

import com.group7.straytostay.model.Review;

import java.util.List;
import java.util.OptionalDouble;

public interface ReviewDao {

    Review insert(Review review);

    List<Review> findByShelterId(long shelterId);

    OptionalDouble averageRatingByShelterId(long shelterId);
}
