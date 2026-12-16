<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>StrayToStay</title>
    <link rel="stylesheet" href="<c:url value='/static/css/main.css'/>">
</head>
<body>
    <main class="container">
        <header class="page-header">
            <a href="<c:url value='/'/>" class="brand">StrayToStay</a>
        </header>

        <section class="search-hero landing-hero">
            <span class="hero-label">ADOPT • FOSTER • LOVE</span>
            <h1>Welcome to StrayToStay</h1>
            <p>Connecting shelters with adopters and foster caregivers.
                Help animals find a loving home and a new beginning.</p>

            <nav class="landing-actions" aria-label="Main navigation">
                <a href="<c:url value='/pets'/>" class="landing-button primary">
                    Browse Pets
                </a>
                <a href="<c:url value='/login'/>" class="landing-button">
                    Log In
                </a>
                <a href="<c:url value='/register'/>" class="landing-button">
                    Register
                </a>
            </nav>
        </section>
    </main>
    <script src="<c:url value='/static/js/main.js'/>"></script>
</body>
</html>