package com.group7.straytostay.dao;

import com.group7.straytostay.model.Inquiry;
import com.group7.straytostay.model.InquiryStatus;

import java.util.List;
import java.util.Optional;

/**
 * Data Access Object interface for the 'inquiries' table.
 */
public interface InquiryDao {

    /**
     * Inserts a new application inquiry. Throws DaoException with SQLState 23505 on duplicate (pet_id, user_id).
     */
    Inquiry insert(Inquiry inquiry);

    /**
     * Finds a single inquiry by primary key ID.
     */
    Optional<Inquiry> findById(long id);

    /**
     * Lists all inquiries submitted for a specific pet, newest first.
     */
    List<Inquiry> findByPetId(long petId);

    /**
     * Lists all inquiries across all pets belonging to a given shelter, newest first.
     */
    List<Inquiry> findByShelterId(long shelterId);

    /**
     * Lists all inquiries submitted by a specific adopter user, newest first.
     */
    List<Inquiry> findByUserId(long userId);

    /**
     * Updates the workflow status of an inquiry (NEW, READ, REPLIED, CLOSED).
     */
    boolean updateStatus(long inquiryId, InquiryStatus status);
}
