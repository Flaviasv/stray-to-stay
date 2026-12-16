<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Shelter Profile - StrayToStay</title>
    <link rel="stylesheet" href="<c:url value='/static/css/main.css'/>">
    <link rel="stylesheet" href="<c:url value='/static/css/dashboard.css'/>">
</head>

<body>
<main class="container">

    <header class="page-header">
        <a href="<c:url value='/'/>" class="brand">StrayToStay</a>
        <h1>Shelter Profile</h1>
    </header>

    <p>Manage your shelter information, contact details and operating hours.</p>

    <c:if test="${param.updated eq 'true'}">
        <div class="dashboard-message" role="status">
            Shelter profile updated successfully.
        </div>
    </c:if>

    <form method="post"
          action="<c:url value='/shelter/profile'/>"
          class="listing-form">

        <input type="hidden" name="csrfToken"
               value="<c:out value='${csrfToken}'/>">

        <h2>Basic Information</h2>

        <label>Shelter Name *
            <input type="text" name="name"
                   value="<c:out value='${shelter.name}'/>"
                   required pattern=".*\S.*">
        </label>

        <label>Description
            <textarea name="description" rows="4"><c:out value="${shelter.description}"/></textarea>
        </label>

        <h2>Contact Information</h2>

        <label>Email
            <input type="email" name="email"
                   value="<c:out value='${shelter.email}'/>">
        </label>

        <label>Phone
            <input type="tel" name="phone"
                   value="<c:out value='${shelter.phone}'/>">
        </label>

        <label>Website
            <input type="text" name="website"
                   value="<c:out value='${shelter.website}'/>">
        </label>

        <h2>Shelter Address</h2>

        <label>Street Address
            <input type="text" name="addressLine"
                   value="<c:out value='${shelter.addressLine}'/>">
        </label>

        <label>City
            <input type="text" name="city"
                   value="<c:out value='${shelter.city}'/>">
        </label>

        <label>Province
            <input type="text" name="province"
                   value="<c:out value='${shelter.province}'/>">
        </label>

        <label>Postal Code
            <input type="text" name="postalCode"
                   value="<c:out value='${shelter.postalCode}'/>">
        </label>

        <h2>Operating Hours</h2>

        <label>Hours of Operation
            <textarea name="hours" rows="4"
                      placeholder="Monday-Friday: 9 AM - 5 PM"><c:out value="${shelter.hours}"/></textarea>
        </label>

        <div class="form-actions">
            <button type="submit">Save Changes</button>
            <a href="<c:url value='/shelter/'/>" class="link">Cancel</a>
        </div>

    </form>

</main>
</body>
</html>