<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Change Animal Status - StrayToStay</title>
    <link rel="stylesheet" href="<c:url value='/static/css/main.css'/>">
</head>
<body>
<main class="container">
    <header class="page-header">
        <a href="<c:url value='/'/>" class="brand">StrayToStay</a>
        <h1>Change Animal Status</h1>
    </header>

    <p>Update the availability status of an animal listing.</p>

    <form method="post"
          action="<c:url value='/shelter/pets/status'/>"
          class="listing-form">

        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="id" value="${pet.id}">

        <h2>Animal Information</h2>

        <p><strong>Animal Name:</strong>
            <c:out value="${pet.name}"/>
        </p>

        <p><strong>Current Status:</strong>
            <c:out value="${pet.status}"/>
        </p>

        <h2>Update Status</h2>

        <label>New Status *
            <select name="status" required>
                <option value="AVAILABLE" ${pet.status == 'AVAILABLE' ? 'selected' : ''}>Available</option>
                <option value="PENDING" ${pet.status == 'PENDING' ? 'selected' : ''}>Pending</option>
                <option value="ADOPTED" ${pet.status == 'ADOPTED' ? 'selected' : ''}>Adopted</option>
                <option value="FOSTERED" ${pet.status == 'FOSTERED' ? 'selected' : ''}>Fostered</option>
                <option value="WITHDRAWN" ${pet.status == 'WITHDRAWN' ? 'selected' : ''}>Withdrawn</option>
            </select>
        </label>

        <div class="form-actions">
            <button type="submit">Update Status</button>
            <a href="<c:url value='/shelter'/>" class="link">Cancel</a>
        </div>

    </form>
</main>
</body>
</html>