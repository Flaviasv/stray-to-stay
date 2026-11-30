<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Log in - StrayToStay</title>
    <link rel="stylesheet" href="<c:url value='/static/css/main.css'/>">
    <link rel="stylesheet" href="<c:url value='/static/css/auth.css'/>">
</head>
<body class="auth-page">
<main class="container auth-card">
    <h1>Log in</h1>
    <c:if test="${registered}"><p>Your account is ready. Please log in.</p></c:if>
    <c:if test="${not empty errors.form}"><p><c:out value="${errors.form}"/></p></c:if>
    <form method="post" action="<c:url value='/login'/>">
        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <label>Email <input type="email" name="email" required value="<c:out value='${email}'/>"></label>
        <label>Password <input type="password" name="password" required></label>
        <button type="submit">Log in</button>
    </form>
    <p><a href="<c:url value='/register'/>">Create an account</a></p>
</main>
</body>
</html>
