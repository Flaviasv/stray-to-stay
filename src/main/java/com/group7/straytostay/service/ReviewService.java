package com.group7.straytostay.service;

import com.group7.straytostay.dao.DaoFactory;
import com.group7.straytostay.dao.ReviewDao;
import com.group7.straytostay.dao.ShelterDao;
import com.group7.straytostay.model.Review;
import com.group7.straytostay.model.Role;
import com.group7.straytostay.model.User;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;
import java.util.OptionalDouble;

public class ReviewService {

    private static final int MAX_COMMENT_LENGTH = 1000;

    private final ReviewDao reviewDao;
    private final ShelterDao shelterDao;

    public ReviewService() {
        this(DaoFactory.reviewDao(), DaoFactory.shelterDao());
    }

    public ReviewService(ReviewDao reviewDao, ShelterDao shelterDao) {
        this.reviewDao = reviewDao;
        this.shelterDao = shelterDao;
    }

    public Review submitReview(long shelterId, User author, int rating, String comment) {
        if (author == null || author.getId() == null) {
            throw new ServiceException(HttpServletResponse.SC_UNAUTHORIZED, "Please log in to continue.");
        }
        if (author.getRole() != Role.ADOPTER) {
            throw new ServiceException(HttpServletResponse.SC_FORBIDDEN, "Only adopters can submit shelter reviews.");
        }
        if (rating < 1 || rating > 5) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Rating must be between 1 and 5.");
        }

        shelterDao.findById(shelterId)
                .orElseThrow(() -> new ServiceException(HttpServletResponse.SC_NOT_FOUND, "Shelter not found."));

        String cleanComment = null;
        if (comment != null && !comment.isBlank()) {
            cleanComment = comment.trim();
            if (cleanComment.length() > MAX_COMMENT_LENGTH) {
                throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST,
                        "Comment must be at most " + MAX_COMMENT_LENGTH + " characters.");
            }
        }

        return reviewDao.insert(new Review(null, shelterId, author.getId(), rating, cleanComment, null));
    }

    public List<Review> getReviewsForShelter(long shelterId) {
        shelterDao.findById(shelterId)
                .orElseThrow(() -> new ServiceException(HttpServletResponse.SC_NOT_FOUND, "Shelter not found."));
        return reviewDao.findByShelterId(shelterId);
    }

    public OptionalDouble getAverageRating(long shelterId) {
        shelterDao.findById(shelterId)
                .orElseThrow(() -> new ServiceException(HttpServletResponse.SC_NOT_FOUND, "Shelter not found."));
        return reviewDao.averageRatingByShelterId(shelterId);
    }
}
