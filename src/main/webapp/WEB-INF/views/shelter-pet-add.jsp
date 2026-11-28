<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Add Animal - StrayToStay</title>
    <link rel="stylesheet" href="<c:url value='/static/css/main.css'/>">
</head>
<body>
<main class="container">
    <header class="page-header">
        <a href="<c:url value='/'/>" class="brand">StrayToStay</a>
        <h1>Add Animal</h1>
    </header>

    <p>Enter the animal's information to create a new listing.</p>

    <form method="post"
          action="<c:url value='/shelter/pets/add'/>"
          enctype="multipart/form-data"
          class="listing-form">

        <input type="hidden" name="csrfToken" value="${csrfToken}">

        <h2>Basic Information</h2>

        <label>Animal Name *
            <input type="text" name="name" maxlength="80" required>
        </label>

        <label>Species *
            <select name="species" required>
                <option value="">Select species</option>
                <option value="DOG">Dog</option>
                <option value="CAT">Cat</option>
                <option value="RABBIT">Rabbit</option>
                <option value="BIRD">Bird</option>
                <option value="OTHER">Other</option>
            </select>
        </label>

        <label>Breed
            <input type="text" name="breed" maxlength="80">
        </label>

        <label>Sex
            <select name="sex">
                <option value="UNKNOWN">Unknown</option>
                <option value="MALE">Male</option>
                <option value="FEMALE">Female</option>
            </select>
        </label>

        <label>Age (months)
            <input type="number" name="ageMonths" min="0">
        </label>

        <label>Size
            <select name="size">
                <option value="">Unknown</option>
                <option value="SMALL">Small</option>
                <option value="MEDIUM">Medium</option>
                <option value="LARGE">Large</option>
            </select>
        </label>

        <h2>Animal Details</h2>

        <label>Description
            <textarea name="description" rows="4"></textarea>
        </label>

        <label>Medical Notes
            <textarea name="medicalNotes" rows="3"></textarea>
        </label>

        <label class="checkbox-label">
            <input type="checkbox" name="vaccinated" value="true">
            Vaccinated
        </label>

        <label class="checkbox-label">
            <input type="checkbox" name="neutered" value="true">
            Neutered / Spayed
        </label>

        <label>Good with Children
            <select name="goodWithKids">
                <option value="">Unknown</option>
                <option value="true">Yes</option>
                <option value="false">No</option>
            </select>
        </label>

        <label>Good with Other Pets
            <select name="goodWithPets">
                <option value="">Unknown</option>
                <option value="true">Yes</option>
                <option value="false">No</option>
            </select>
        </label>

        <h2>Listing Information</h2>

        <label>Listing Type
            <select name="listingType">
                <option value="ADOPTION">Adoption</option>
                <option value="FOSTER">Foster</option>
                <option value="BOTH">Adoption and Foster</option>
            </select>
        </label>

        <label>Animal Photo
            <input type="file" name="photo" accept="image/*">
        </label>
        <small>Optional. Maximum file size: 5 MB.</small>

        <div class="form-actions">
            <button type="submit">Add Animal</button>
            <a href="<c:url value='/shelter'/>" class="link">Cancel</a>
        </div>

    </form>
</main>
</body>
</html>