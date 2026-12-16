<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>My Applications - StrayToStay</title>
    <link rel="stylesheet" href="<c:url value='/static/css/main.css'/>">
</head>
<body>

<main class="container">

    <header class="page-header">
        <a href="<c:url value='/'/>" class="brand">StrayToStay</a>
        <a href="<c:url value='/pets'/>" class="link">Back to search</a>
        <c:if test="${not empty sessionScope.user}">
    <form method="post" action="<c:url value='/logout'/>">
        <input type="hidden" name="csrfToken"
               value="<c:out value='${csrfToken}'/>"/>
        <button type="submit" class="dashboard-logout">
            Log out
        </button>
    </form>
</c:if>
    </header>

    <h1>My Applications</h1>

    <c:if test="${param.submitted eq 'true'}">
        <p class="success-message">
            Your inquiry was submitted successfully!
        </p>
    </c:if>

    <c:choose>
        <c:when test="${empty inquiries}">
            <p>You have not submitted any applications yet.</p>
        </c:when>

        <c:otherwise>
            <c:forEach var="inquiry" items="${inquiries}">
                <article class="pet-detail">
                    <h2>Application #<c:out value="${inquiry.id}"/></h2>

                    <p>Pet ID: <c:out value="${inquiry.petId}"/></p>

                    <p>Type: <c:out value="${inquiry.inquiryType}"/></p>

                    <p>Status: <c:out value="${inquiry.status}"/></p>

                    <p>Message: <c:out value="${inquiry.message}"/></p>

                    <p>Submitted: <c:out value="${inquiry.createdAt}"/></p>
                </article>
            </c:forEach>
        </c:otherwise>
    </c:choose>

</main>

</body>
</html>