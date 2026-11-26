package com.group7.straytostay.dao;

import com.group7.straytostay.model.Pet;
import com.group7.straytostay.model.PetStatus;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for the 'pets' table.
 */
public interface PetDao {

    /**
     * Finds a single pet by its primary key ID.
     */
    Optional<Pet> findById(long id);

    /**
     * Lists all pets belonging to a specific shelter, newest first.
     */
    List<Pet> findByShelterId(long shelterId);

    /**
     * Resolves the shelter ID owned by a given SHELTER_STAFF user ID.
     */
    Optional<Long> findShelterIdByOwnerUserId(long ownerUserId);

    /**
     * Inserts a new pet record and returns the saved Pet with generated ID and timestamps.
     */
    Pet insert(Pet pet);

    /**
     * Updates an existing pet's editable fields (scoped to its shelter_id for safety).
     */
    boolean update(Pet pet);

    /**
     * Updates only the lifecycle status of a pet (e.g., AVAILABLE -> PENDING/ADOPTED).
     */
    boolean updateStatus(long petId, PetStatus status);

    /**
     * Permanently deletes a pet record by ID.
     */
    boolean delete(long id);
}
