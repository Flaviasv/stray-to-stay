package com.group7.straytostay.service;

import com.group7.straytostay.dao.ReviewDao;
import com.group7.straytostay.dao.ShelterDao;
import com.group7.straytostay.model.Review;
import com.group7.straytostay.model.Role;
import com.group7.straytostay.model.Shelter;
import com.group7.straytostay.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ReviewServiceTest {

    private ReviewDao reviews;
    private ShelterDao shelters;
    private ReviewService service;

    @BeforeEach
    void setUp() {
        reviews = mock(ReviewDao.class);
        shelters = mock(ShelterDao.class);
        service = new ReviewService(reviews, shelters);
    }

    @Test
    void adopterCanSubmitMultipleReviewsWithoutComment() {
        User adopter = userWithRole(5L, Role.ADOPTER);
        when(shelters.findById(1L)).thenReturn(Optional.of(shelter(1L)));
        when(reviews.insert(any(Review.class))).thenAnswer(inv -> {
            Review r = inv.getArgument(0);
            return new Review(99L, r.getShelterId(), r.getUserId(), r.getRating(), r.getComment(), Instant.now());
        });

        Review first = service.submitReview(1L, adopter, 5, "   ");
        Review second = service.submitReview(1L, adopter, 4, "Friendly staff");

        assertNull(first.getComment());
        assertEquals("Friendly staff", second.getComment());
        verify(reviews, times(2)).insert(any(Review.class));
    }

    @Test
    void nonAdopterIsRejectedWith403() {
        User staff = userWithRole(2L, Role.SHELTER_STAFF);

        ServiceException ex = assertThrows(ServiceException.class, () -> service.submitReview(1L, staff, 5, "Great"));

        assertEquals(403, ex.getStatusCode());
        verify(reviews, never()).insert(any(Review.class));
    }

    @Test
    void outOfRangeRatingIsRejectedWith400() {
        User adopter = userWithRole(5L, Role.ADOPTER);

        assertEquals(400, assertThrows(ServiceException.class, () -> service.submitReview(1L, adopter, 0, "Bad"))
                .getStatusCode());
        assertEquals(400, assertThrows(ServiceException.class, () -> service.submitReview(1L, adopter, 6, "Too high"))
                .getStatusCode());
        verify(reviews, never()).insert(any(Review.class));
    }

    @Test
    void averageRatingHandlesNoReviews() {
        when(shelters.findById(1L)).thenReturn(Optional.of(shelter(1L)));
        when(reviews.averageRatingByShelterId(1L)).thenReturn(OptionalDouble.empty());

        assertTrue(service.getAverageRating(1L).isEmpty());
    }

    private static Shelter shelter(long id) {
        return new Shelter(id, 50L, "Ottawa Shelter", null, null, null,
                null, null, "Ottawa", "ON", null);
    }

    private static User userWithRole(long id, Role role) {
        User u = mock(User.class);
        when(u.getId()).thenReturn(id);
        when(u.getRole()).thenReturn(role);
        return u;
    }
}