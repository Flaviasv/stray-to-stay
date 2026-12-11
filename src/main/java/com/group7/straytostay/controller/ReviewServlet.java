package com.group7.straytostay.controller;

import com.group7.straytostay.model.Review;
import com.group7.straytostay.model.User;
import com.group7.straytostay.service.ReviewService;
import com.group7.straytostay.service.ServiceException;
import com.group7.straytostay.util.InputValidator;
import com.group7.straytostay.util.SessionKeys;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.OptionalDouble;

@WebServlet(urlPatterns = { "/shelters/reviews" })
public class ReviewServlet extends HttpServlet {

    private final ReviewService reviewService;

    public ReviewServlet() {
        this(new ReviewService());
    }

    public ReviewServlet(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            long shelterId = requirePositiveLong(req.getParameter("shelterId"), "shelterId");
            List<Review> reviews = reviewService.getReviewsForShelter(shelterId);
            OptionalDouble average = reviewService.getAverageRating(shelterId);

            req.setAttribute("shelterId", shelterId);
            req.setAttribute("reviews", reviews);
            req.setAttribute("averageRating", average.isPresent() ? average.getAsDouble() : null);
            req.getRequestDispatcher("/WEB-INF/views/shelter-reviews.jsp").forward(req, resp);
        } catch (ServiceException e) {
            handleServiceException(req, resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            HttpSession session = req.getSession(false);
            User user = session == null ? null : (User) session.getAttribute(SessionKeys.USER);

            long shelterId = requirePositiveLong(req.getParameter("shelterId"), "shelterId");
            Integer rating = InputValidator.parseInteger(req.getParameter("rating"));
            if (rating == null) {
                throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST,
                        "Rating must be a whole number from 1 to 5.");
            }

            reviewService.submitReview(shelterId, user, rating, req.getParameter("comment"));
            resp.sendRedirect(req.getContextPath() + "/shelters/reviews?shelterId=" + shelterId + "&submitted=true");
        } catch (ServiceException e) {
            handleServiceException(req, resp, e);
        }
    }

    private long requirePositiveLong(String raw, String fieldName) {
        long value = InputValidator.parseLong(raw, -1L);
        if (value <= 0) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Invalid numeric parameter: " + fieldName);
        }
        return value;
    }

    private void handleServiceException(HttpServletRequest req, HttpServletResponse resp, ServiceException e)
            throws IOException {
        if (e.getStatusCode() == HttpServletResponse.SC_UNAUTHORIZED) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        resp.sendError(e.getStatusCode(), e.getMessage());
    }
}