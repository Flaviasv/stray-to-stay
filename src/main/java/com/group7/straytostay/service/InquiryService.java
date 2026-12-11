package com.group7.straytostay.service;

import com.group7.straytostay.dao.DaoException;
import com.group7.straytostay.dao.DaoFactory;
import com.group7.straytostay.dao.InquiryDao;
import com.group7.straytostay.dao.PetDao;
import com.group7.straytostay.model.Inquiry;
import com.group7.straytostay.model.InquiryStatus;
import com.group7.straytostay.model.InquiryType;
import com.group7.straytostay.model.ListingType;
import com.group7.straytostay.model.Pet;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;
import java.util.Optional;

/**
 * Business logic, validation, and authorization rules for adoption/foster applications.
 */
public class InquiryService {

    private final InquiryDao inquiryDao;
    private final PetDao petDao;

    /**
     * Default constructor uses DaoFactory so unit tests can inject mock DAOs.
     */
    public InquiryService() {
        this(DaoFactory.inquiryDao(), DaoFactory.petDao());
    }

    public InquiryService(InquiryDao inquiryDao, PetDao petDao) {
        this.inquiryDao = inquiryDao;
        this.petDao = petDao;
    }

    /**
     * Submits a new adoption or foster inquiry from an ADOPTER user.
     * Validates pet availability, matching listing type, and prevents duplicate inquiries.
     */
    public Inquiry submitInquiry(long petId, long userId, InquiryType inquiryType, String message) {
        if (inquiryType == null) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Inquiry type (ADOPTION or FOSTER) is required.");
        }
        if (message == null || message.isBlank()) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Please include a message with your application.");
        }

        // Verify the target pet exists and is currently open for applications
        Pet pet = petDao.findById(petId)
                .orElseThrow(() -> new ServiceException(HttpServletResponse.SC_NOT_FOUND, "Pet listing not found."));

        if (!pet.isAvailable()) {
            throw new ServiceException(
                    HttpServletResponse.SC_CONFLICT,
                    "This pet is no longer available for new applications."
            );
        }

        // Verify the pet's listing type supports the requested inquiry type (ADOPTION vs FOSTER)
        if (!isListingCompatible(pet.getListingType(), inquiryType)) {
            throw new ServiceException(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "This pet is only listed for " + pet.getListingType().name() + "."
            );
        }

        Inquiry draft = new Inquiry(
                null,
                petId,
                userId,
                message.trim(),
                inquiryType,
                InquiryStatus.NEW,
                null
        );

        try {
            return inquiryDao.insert(draft);
        } catch (DaoException e) {
            // Translate PostgreSQL unique constraint violation uq_inquiry_per_user_pet (23505)
            if (e.isUniqueViolation()) {
                throw new ServiceException(
                        HttpServletResponse.SC_CONFLICT,
                        "You have already submitted an application for this pet."
                );
            }
            throw e;
        }
    }

    /**
     * Lists all applications submitted by a specific adopter user.
     */
    public List<Inquiry> getInquiriesForAdopter(long userId) {
        return inquiryDao.findByUserId(userId);
    }

    /**
     * Lists all incoming applications across all pets belonging to the shelter owned by userId.
     */
    public List<Inquiry> getInquiriesForShelterStaff(long staffUserId) {
        long shelterId = resolveShelterId(staffUserId);
        return inquiryDao.findByShelterId(shelterId);
    }

    /**
     * Lists all applications for a specific pet, verifying that the requesting staff user owns that pet's shelter.
     */
    public List<Inquiry> getInquiriesForPet(long petId, long staffUserId) {
        long shelterId = resolveShelterId(staffUserId);
        Pet pet = petDao.findById(petId)
                .orElseThrow(() -> new ServiceException(HttpServletResponse.SC_NOT_FOUND, "Pet listing not found."));

        if (pet.getShelterId() != shelterId) {
            throw new ServiceException(HttpServletResponse.SC_FORBIDDEN, "You do not have permission to view applications for this pet.");
        }
        return inquiryDao.findByPetId(petId);
    }

    /**
     * Updates an inquiry's workflow status (NEW, READ, REPLIED, CLOSED) after verifying shelter ownership.
     */
    public void updateInquiryStatus(long inquiryId, InquiryStatus newStatus, long staffUserId) {
        if (newStatus == null) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "A valid inquiry status is required.");
        }

        long shelterId = resolveShelterId(staffUserId);

        Inquiry inquiry = inquiryDao.findById(inquiryId)
                .orElseThrow(() -> new ServiceException(HttpServletResponse.SC_NOT_FOUND, "Application inquiry not found."));

        // Verify the inquiry's pet belongs to the logged-in shelter staff member's shelter
        Optional<Pet> petOpt = petDao.findById(inquiry.getPetId());
        if (petOpt.isEmpty() || petOpt.get().getShelterId() != shelterId) {
            throw new ServiceException(
                    HttpServletResponse.SC_FORBIDDEN,
                    "You do not have permission to update this application."
            );
        }

                if (inquiry.getStatus() != null && inquiry.getStatus().isOutcome() && inquiry.getStatus() != newStatus) {
            throw new ServiceException(
                    HttpServletResponse.SC_CONFLICT,
                    "This application has already been " + inquiry.getStatus().name().toLowerCase() + "."
            );
        }

        boolean updated = inquiryDao.updateStatus(inquiryId, newStatus);
        if (!updated) {
            throw new ServiceException(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Failed to update application status.");
        }
    }

    /**
     * Resolves the shelter ID owned by the logged-in SHELTER_STAFF user.
     */
    private long resolveShelterId(long ownerUserId) {
        return petDao.findShelterIdByOwnerUserId(ownerUserId)
                .orElseThrow(() -> new ServiceException(
                        HttpServletResponse.SC_FORBIDDEN,
                        "No shelter profile is linked to your account."
                ));
    }

    /**
     * Checks whether a pet's ListingType (ADOPTION, FOSTER, BOTH) permits the requested InquiryType.
     */
    private boolean isListingCompatible(ListingType listingType, InquiryType inquiryType) {
        if (listingType == ListingType.BOTH) {
            return true;
        }
        return listingType.name().equals(inquiryType.name());
    }
}