<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Create an account - StrayToStay</title>
    <link rel="stylesheet" href="<c:url value='/static/css/main.css'/>">
    <link rel="stylesheet" href="<c:url value='/static/css/auth.css'/>">
</head>
<body class="auth-page">
<main class="container auth-card">
    <h1>Create an account</h1>
    <c:forEach var="e" items="${errors}"><p><c:out value="${e.value}"/></p></c:forEach>
    <form method="post" action="<c:url value='/register'/>">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <label>Name <input name="fullName" maxlength="120" required value="<c:out value='${fullName}'/>"></label>
        <label>Email <input type="email" name="email" required value="<c:out value='${email}'/>"></label>
        <label>Password <input type="password" name="password" minlength="8" maxlength="72" required></label>
        <label>I am
            <select name="role">
                <option value="ADOPTER">an adopter or foster caregiver</option>
                <option value="SHELTER_STAFF" ${role == 'SHELTER_STAFF' ? 'selected' : ''}>shelter staff</option>
            </select>
        </label>
        <p>Only for shelter staff:</p>
        <label>Shelter name <input name="shelterName" maxlength="160" value="<c:out value='${shelterName}'/>"></label>
        <label>City <input name="city" maxlength="80" value="<c:out value='${city}'/>"></label>
        <button type="submit">Create account</button>
    </form>
    <p><a href="<c:url value='/login'/>">I already have an account</a></p>
</main>
</body>
</html>
