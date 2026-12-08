package com.group7.straytostay.dao;

import com.group7.straytostay.model.PetPhoto;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for the 'pet_photos' table.
 */
public interface PetPhotoDao {

    /**
     * Inserts photo metadata and returns the saved PetPhoto with generated ID and timestamp.
     */
    PetPhoto insert(PetPhoto photo);

    /**
     * Lists all photos for a given pet, ordered with the primary photo first.
     */
    List<PetPhoto> findByPetId(long petId);

    /**
     * Finds a photo by the file name the server gave it.
     */
    Optional<PetPhoto> findByStoredName(String storedName);

    /**
     * Finds the primary photo for a pet if one exists.
     */
    Optional<PetPhoto> findPrimaryByPetId(long petId);

    /**
     * Resets is_primary to FALSE for all photos of a pet before assigning a new primary photo.
     */
    void clearPrimaryForPet(long petId);

    /**
     * Deletes a photo record by ID.
     */
    boolean delete(long id);
}
