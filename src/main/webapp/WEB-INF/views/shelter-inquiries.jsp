<%@ page contentType="text/html;charset=UTF-8" language="java" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <!DOCTYPE html>
        <html lang="en">

        <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>Shelter Applications - StrayToStay</title>
            <link rel="stylesheet" href="<c:url value='/static/css/main.css'/>">
        </head>

        <body>

            <main class="container">

                <header class="page-header">
                    <a href="<c:url value='/'/>" class="brand">StrayToStay</a>
                    <a href="<c:url value='/shelter/pets'/>" class="link">Back to Dashboard</a>
                </header>

                <h1>Shelter Applications</h1>

                <c:if test="${param.statusUpdated eq 'true'}">
                    <p class="success-message">
                        Application status updated successfully!
                    </p>
                </c:if>

                <c:choose>
                    <c:when test="${empty inquiries}">
                        <p>No applications found.</p>
                    </c:when>

                    <c:otherwise>
                        <c:forEach var="inquiry" items="${inquiries}">
                            <article class="pet-detail">

                                <h2>Application #
                                    <c:out value="${inquiry.id}" />
                                </h2>

                                <p>Pet ID:
                                    <c:out value="${inquiry.petId}" />
                                </p>

                                <p>User ID:
                                    <c:out value="${inquiry.userId}" />
                                </p>

                                <p>Type:
                                    <c:out value="${inquiry.inquiryType}" />
                                </p>

                                <p>Status:
                                    <c:out value="${inquiry.status}" />
                                </p>

                                <p>Message:
                                    <c:out value="${inquiry.message}" />
                                </p>

                                <p>Submitted:
                                    <c:out value="${inquiry.createdAt}" />
                                </p>

                                <c:if test="${inquiry.status ne 'APPROVED' and inquiry.status ne 'DENIED'}">
                                <form method="post" action="<c:url value='/shelter/inquiries/status'/>">

                                    <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">

                                    <input type="hidden" name="id" value="${inquiry.id}">

                                    <label>Update status</label>

                                    <select name="status" required>
                                        <option value="NEW" ${inquiry.status eq 'NEW' ? 'selected' : '' }>New</option>
                                        <option value="READ" ${inquiry.status eq 'READ' ? 'selected' : '' }>Read
                                        </option>
                                        <option value="REPLIED" ${inquiry.status eq 'REPLIED' ? 'selected' : '' }>
                                            Replied</option>
                                        <option value="CLOSED" ${inquiry.status eq 'CLOSED' ? 'selected' : '' }>Closed
                                        </option>
                                    </select>

                                    <button type="submit">Update status</button>

                                </form>
                                </c:if>
                               <c:if test="${inquiry.status ne 'APPROVED' and inquiry.status ne 'DENIED' and inquiry.status ne 'CLOSED'}">
                                    <form method="post" action="<c:url value='/shelter/inquiries/status'/>"
                                        class="inquiry-actions">

                                        <input type="hidden" name="csrfToken" value="<c:out value='${csrfToken}'/>">

                                        <input type="hidden" name="id" value="${inquiry.id}">

                                        <button type="submit" name="status" value="APPROVED" class="approve-button">
                                            Approve
                                        </button>

                                        <button type="submit" name="status" value="DENIED" class="deny-button">
                                            Deny
                                        </button>

                                    </form>
                                </c:if>

                            </article>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>

            </main>

        </body>

        </html>