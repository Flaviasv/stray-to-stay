package com.group7.straytostay.service;

import com.group7.straytostay.dao.DaoFactory;
import com.group7.straytostay.dao.PetDao;
import com.group7.straytostay.model.PageResult;
import com.group7.straytostay.model.Pet;
import com.group7.straytostay.model.PetSearchCriteria;
import com.group7.straytostay.model.PetStatus;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;
import java.util.Optional;

/**
 * Business logic, validation and shelter ownership checks for pet listings.
 * Search is public; every change to a listing checks that the pet belongs to the caller's shelter.
 */
public class PetService {

    private final PetDao petDao;

    /**
     * Default constructor uses DaoFactory so tests can swap in mock DAOs.
     */
    public PetService() {
        this(DaoFactory.petDao());
    }

    public PetService(PetDao petDao) {
        this.petDao = petDao;
    }

    // --- Public browsing ---------------------------------------------------

    /** One page of available pets matching the criteria, newest first. */
    public PageResult<Pet> search(PetSearchCriteria criteria) {
        List<Pet> items = petDao.search(criteria);
        int total = petDao.countSearch(criteria);
        return new PageResult<>(items, criteria.getPage(), criteria.getPageSize(), total);
    }

    public Optional<Pet> findById(long id) {
        return petDao.findById(id);
    }

    // --- Shelter staff listing management -----------------------------------

    /**
     * Resolves the shelter ID belonging to the logged-in SHELTER_STAFF user.
     * Throws 403 Forbidden if the user does not own a registered shelter.
     */
    public long getShelterIdForUser(long userId) {
        return petDao.findShelterIdByOwnerUserId(userId)
                .orElseThrow(() -> new ServiceException(
                        HttpServletResponse.SC_FORBIDDEN,
                        "No shelter profile is linked to your account."
                ));
    }

    /**
     * Retrieves all pets managed by a specific shelter, newest first, whatever their status.
     */
    public List<Pet> getPetsForShelter(long shelterId) {
        return petDao.findByShelter(shelterId);
    }

    /**
     * Fetches a pet by ID and verifies that it belongs to the requesting shelter.
     */
    public Pet getOwnedPet(long petId, long shelterId) {
        Optional<Pet> petOpt = petDao.findById(petId);
        if (petOpt.isEmpty()) {
            throw new ServiceException(HttpServletResponse.SC_NOT_FOUND, "Pet listing not found.");
        }

        Pet pet = petOpt.get();
        if (pet.getShelterId() != shelterId) {
            throw new ServiceException(
                    HttpServletResponse.SC_FORBIDDEN,
                    "You do not have permission to access this pet listing."
            );
        }
        return pet;
    }

    /**
     * Validates and creates a new pet listing for the given shelter.
     */
    public Pet createPet(Pet draftPet, long shelterId) {
        validatePetFields(draftPet);

        // Enforce server-side shelterId and initial AVAILABLE status
        Pet validatedPet = draftPet.toBuilder()
                .id(null)
                .shelterId(shelterId)
                .status(PetStatus.AVAILABLE)
                .build();

        return petDao.insert(validatedPet);
    }

    /**
     * Validates and updates an existing pet listing after verifying shelter ownership.
     */
    public void updatePet(Pet updatedDraft, long shelterId) {
        if (updatedDraft.getId() == null) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Pet ID is required for editing.");
        }

        // Verify pet exists and belongs to this shelter
        Pet existing = getOwnedPet(updatedDraft.getId(), shelterId);
        validatePetFields(updatedDraft);

        // Preserve immutable fields (id, shelterId, current status) while updating editable attributes
        Pet merged = updatedDraft.toBuilder()
                .id(existing.getId())
                .shelterId(shelterId)
                .status(existing.getStatus())
                .build();

        boolean updated = petDao.update(merged);
        if (!updated) {
            throw new ServiceException(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to update pet listing.");
        }
    }

    /**
     * Updates a pet's lifecycle status (AVAILABLE, PENDING, ADOPTED, FOSTERED, WITHDRAWN)
     * after verifying shelter ownership.
     */
    public void updatePetStatus(long petId, PetStatus newStatus, long shelterId) {
        if (newStatus == null) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "A valid status is required.");
        }

        // Verify ownership before mutating status
        getOwnedPet(petId, shelterId);

        boolean updated = petDao.updateStatus(petId, newStatus);
        if (!updated) {
            throw new ServiceException(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to update pet status.");
        }
    }

    /**
     * Validates core required fields and value bounds matching PostgreSQL schema constraints.
     */
    private void validatePetFields(Pet pet) {
        if (pet.getName() == null || pet.getName().isBlank() || pet.getName().length() > 80) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Pet name must be between 1 and 80 characters.");
        }
        if (pet.getSpecies() == null) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Species is required.");
        }
        if (pet.getBreed() != null && pet.getBreed().length() > 80) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Breed cannot exceed 80 characters.");
        }
        if (pet.getAgeMonths() != null && pet.getAgeMonths() < 0) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Age in months cannot be negative.");
        }
    }
}
