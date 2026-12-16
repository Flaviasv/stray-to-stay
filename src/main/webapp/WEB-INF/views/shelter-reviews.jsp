<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Shelter Reviews - StrayToStay</title>
    <link rel="stylesheet" href="<c:url value='/static/css/main.css'/>">
</head>
<body>
<main class="container">

    <header class="page-header">
        <a href="<c:url value='/'/>" class="brand">StrayToStay</a>
        <a href="<c:url value='/pets'/>" class="link">&laquo; Back to search</a>
    </header>

    <section class="reviews-hero">
        <h1>Shelter Reviews</h1>
        <p>Read about other adopters' experiences and share your own.</p>

        <c:choose>
            <c:when test="${not empty averageRating}">
                <div class="reviews-average">
                    <span class="review-stars" aria-hidden="true">&#9733;</span>
                    <strong>
                        <fmt:formatNumber value="${averageRating}" maxFractionDigits="1" minFractionDigits="1"/> / 5
                    </strong>
                    <span>(${reviews.size()} reviews)</span>
                </div>
            </c:when>
            <c:otherwise>
                <p>No ratings yet.</p>
            </c:otherwise>
        </c:choose>
    </section>

    <c:if test="${param.submitted eq 'true'}">
        <div class="review-success" role="status">
            Your review was submitted successfully.
        </div>
    </c:if>

    <section class="reviews-section">
        <h2>Adopter Reviews</h2>

        <c:choose>
            <c:when test="${empty reviews}">
                <div class="review-card">
                    <p>No reviews yet. Be the first to share your experience!</p>
                </div>
            </c:when>

            <c:otherwise>
                <c:forEach var="review" items="${reviews}">
                    <article class="review-card">
                        <strong>Adopter</strong>

                        <div class="review-stars" aria-label="Rating: ${review.rating} out of 5">
                            <c:forEach var="star" begin="1" end="5">
                                <c:choose>
                                    <c:when test="${star le review.rating}">&#9733;</c:when>
                                    <c:otherwise>&#9734;</c:otherwise>
                                </c:choose>
                            </c:forEach>
                        </div>

                        <c:if test="${not empty review.comment}">
                            <p class="review-comment"><c:out value="${review.comment}"/></p>
                        </c:if>
                    </article>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>

    <c:choose>
        <c:when test="${not empty sessionScope.user and sessionScope.user.role eq 'ADOPTER'}">

            <form class="listing-form" method="post"
                  action="<c:url value='/shelters/reviews'/>">

                <h2>Write a Review</h2>

                <input type="hidden" name="csrfToken"
                       value="<c:out value='${csrfToken}'/>">

                <input type="hidden" name="shelterId"
                       value="<c:out value='${shelterId}'/>">

                <label>
                    Rating *
                    <select name="rating" required>
                        <option value="">Select a rating</option>
                        <option value="5">5 - Excellent</option>
                        <option value="4">4 - Very good</option>
                        <option value="3">3 - Good</option>
                        <option value="2">2 - Fair</option>
                        <option value="1">1 - Poor</option>
                    </select>
                </label>

                <label>
                    Comment (optional)
                    <textarea name="comment" rows="5"
                              maxlength="1000"
                              placeholder="Share your experience with this shelter..."></textarea>
                </label>

                <small>Maximum 1,000 characters.</small>

                <div class="form-actions">
                    <button type="submit">Submit Review</button>
                </div>

            </form>

        </c:when>

        <c:when test="${empty sessionScope.user}">
            <div class="review-card">
                <p>Please <a href="<c:url value='/login'/>">log in</a>
                    as an adopter to leave a review.</p>
            </div>
        </c:when>

        <c:otherwise>
            <div class="review-card">
                <p>Only adopters can submit shelter reviews.</p>
            </div>
        </c:otherwise>
    </c:choose>

</main>
</body>
</html>