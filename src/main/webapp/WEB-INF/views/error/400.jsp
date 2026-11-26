<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><title>Please check the form</title></head>
<body>
    <main class="container">
        <h1>Please check the form</h1>
        <p><c:out value="${requestScope['jakarta.servlet.error.message']}"/></p>
        <p><a href="javascript:history.back()">Go back</a> and try again.</p>
    </main>
</body>
</html>
