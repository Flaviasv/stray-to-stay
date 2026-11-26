<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Edit Animal - StrayToStay</title>
    <link rel="stylesheet" href="<c:url value='/static/css/main.css'/>">
</head>
<body>
<main class="container">
    <header class="page-header">
        <a href="<c:url value='/'/>" class="brand">StrayToStay</a>
        <h1>Edit Animal</h1>
    </header>

    <p>Update the animal's existing listing information.</p>

    <form method="post"
          action="<c:url value='/shelter/pets/edit'/>"
          enctype="multipart/form-data"
          class="listing-form">

        <input type="hidden" name="csrfToken" value="${csrfToken}">
        <input type="hidden" name="id" value="${pet.id}">

        <h2>Basic Information</h2>

        <label>Animal Name *
            <input type="text" name="name" maxlength="80"
                   value="<c:out value='${pet.name}'/>" required>
        </label>

        <label>Species *
            <select name="species" required>
                <option value="DOG" ${pet.species == 'DOG' ? 'selected' : ''}>Dog</option>
                <option value="CAT" ${pet.species == 'CAT' ? 'selected' : ''}>Cat</option>
                <option value="RABBIT" ${pet.species == 'RABBIT' ? 'selected' : ''}>Rabbit</option>
                <option value="BIRD" ${pet.species == 'BIRD' ? 'selected' : ''}>Bird</option>
                <option value="OTHER" ${pet.species == 'OTHER' ? 'selected' : ''}>Other</option>
            </select>
        </label>

        <label>Breed
            <input type="text" name="breed" maxlength="80"
                   value="<c:out value='${pet.breed}'/>">
        </label>

        <label>Sex
            <select name="sex">
                <option value="UNKNOWN" ${pet.sex == 'UNKNOWN' ? 'selected' : ''}>Unknown</option>
                <option value="MALE" ${pet.sex == 'MALE' ? 'selected' : ''}>Male</option>
                <option value="FEMALE" ${pet.sex == 'FEMALE' ? 'selected' : ''}>Female</option>
            </select>
        </label>

        <label>Age (months)
            <input type="number" name="ageMonths" min="0"
                   value="<c:out value='${pet.ageMonths}'/>">
        </label>

        <label>Size
            <select name="size">
                <option value="" ${empty pet.size ? 'selected' : ''}>Unknown</option>
                <option value="SMALL" ${pet.size == 'SMALL' ? 'selected' : ''}>Small</option>
                <option value="MEDIUM" ${pet.size == 'MEDIUM' ? 'selected' : ''}>Medium</option>
                <option value="LARGE" ${pet.size == 'LARGE' ? 'selected' : ''}>Large</option>
            </select>
        </label>

        <h2>Animal Details</h2>

        <label>Description
            <textarea name="description" rows="4"><c:out value="${pet.description}"/></textarea>
        </label>

        <label>Medical Notes
            <textarea name="medicalNotes" rows="3"><c:out value="${pet.medicalNotes}"/></textarea>
        </label>

        <label class="checkbox-label">
            <input type="checkbox" name="vaccinated" value="true"
                   ${pet.vaccinated ? 'checked' : ''}>
            Vaccinated
        </label>

        <label class="checkbox-label">
            <input type="checkbox" name="neutered" value="true"
                   ${pet.neutered ? 'checked' : ''}>
            Neutered / Spayed
        </label>

        <label>Good with Children
            <select name="goodWithKids">
                <option value="" ${pet.goodWithKids == null ? 'selected' : ''}>Unknown</option>
                <option value="true" ${pet.goodWithKids != null && pet.goodWithKids ? 'selected' : ''}>Yes</option>
                <option value="false" ${pet.goodWithKids != null && !pet.goodWithKids ? 'selected' : ''}>No</option>
            </select>
        </label>

        <label>Good with Other Pets
            <select name="goodWithPets">
                <option value="" ${pet.goodWithPets == null ? 'selected' : ''}>Unknown</option>
                <option value="true" ${pet.goodWithPets != null && pet.goodWithPets ? 'selected' : ''}>Yes</option>
                <option value="false" ${pet.goodWithPets != null && !pet.goodWithPets ? 'selected' : ''}>No</option>
            </select>
        </label>

        <h2>Listing Information</h2>

        <label>Listing Type
            <select name="listingType">
                <option value="ADOPTION" ${pet.listingType == 'ADOPTION' ? 'selected' : ''}>Adoption</option>
                <option value="FOSTER" ${pet.listingType == 'FOSTER' ? 'selected' : ''}>Foster</option>
                <option value="BOTH" ${pet.listingType == 'BOTH' ? 'selected' : ''}>Adoption and Foster</option>
            </select>
        </label>

        <label>Upload Animal Photo
            <input type="file" name="photo" accept="image/*">
        </label>
        <small>Optional. Maximum file size: 5 MB.</small>

        <div class="form-actions">
            <button type="submit">Save Changes</button>
            <a href="<c:url value='/shelter'/>" class="link">Cancel</a>
        </div>

    </form>
</main>
</body>
</html>