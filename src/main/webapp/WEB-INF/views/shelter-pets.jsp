
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Shelter Dashboard - StrayToStay</title>
    <link rel="stylesheet" href="<c:url value='/static/css/main.css'/>">
    <link rel="stylesheet" href="<c:url value='/static/css/dashboard.css'/>">
</head>

<body>
<main class="container shelter-dashboard">

    <header class="page-header">
        <a href="<c:url value='/'/>" class="brand">StrayToStay</a>

        <form method="post" action="<c:url value='/logout'/>">
            <input type="hidden" name="csrfToken"
                   value="<c:out value='${csrfToken}'/>">
            <button type="submit" class="dashboard-logout">Log out</button>
        </form>
    </header>

    <section class="dashboard-hero">
        <span class="dashboard-label">SHELTER MANAGEMENT</span>
        <h1><c:out value="${shelter.name}"/></h1>
        <p><c:out value="${shelter.city}"/></p>
        <p>Manage your animal listings and help pets find their next home.</p>
    </section>

    <c:if test="${not empty message}">
        <div class="dashboard-message" role="status">
            <c:out value="${message}"/>
        </div>
    </c:if>

    <section class="dashboard-toolbar">
        <div>
            <h2>Your animal listings</h2>
            <p>View, edit and update your animals.</p>
        </div>


        <div>
            <a href="<c:url value='/shelter/profile'/>"
               class="dashboard-primary">Edit Shelter Profile</a>

            <a href="<c:url value='/shelter/inquiries'/>"
               class="dashboard-primary">View Applications</a>

            <a href="<c:url value='/shelter/pets/add'/>"
               class="dashboard-primary">+ Add Animal</a>
        </div>

    </section>

    <c:choose>
        <c:when test="${empty pets}">
            <div class="dashboard-empty">
                <h3>No animal listings yet</h3>
                <p>Add your first animal to get started.</p>
            </div>
        </c:when>

        <c:otherwise>
            <div class="dashboard-table-wrapper">
                <table class="dashboard-table">
                    <thead>
                        <tr>
                            <th scope="col">Animal</th>
                            <th scope="col">Species</th>
                            <th scope="col">Breed</th>
                            <th scope="col">Age</th>
                            <th scope="col">Listing type</th>
                            <th scope="col">Status</th>
                            <th scope="col">Actions</th>
                        </tr>
                    </thead>

                    <tbody>
                        <c:forEach var="pet" items="${pets}">

                            <c:url var="editUrl" value="/shelter/pets/edit">
                                <c:param name="id" value="${pet.id}"/>
                            </c:url>

                            <c:url var="statusUrl" value="/shelter/pets/status">
                                <c:param name="id" value="${pet.id}"/>
                            </c:url>

                            <tr>
                                <td class="dashboard-animal-name">
                                    <c:out value="${pet.name}"/>
                                </td>
                                <td><c:out value="${pet.species}"/></td>
                                <td><c:out value="${pet.breed}" default="Unknown"/></td>
                                <td><c:out value="${pet.ageDisplay}"/></td>
                                <td><c:out value="${pet.listingType}"/></td>

                                <td>
                                    <span class="dashboard-status">
                                        <c:out value="${pet.status}"/>
                                    </span>
                                </td>

                                <td>
                                    <div class="dashboard-actions">
                                        <a href="${editUrl}">Edit</a>
                                        <a href="${statusUrl}">Change status</a>
                                    </div>
                                </td>
                            </tr>

                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>

</main>
</body>
</html>
