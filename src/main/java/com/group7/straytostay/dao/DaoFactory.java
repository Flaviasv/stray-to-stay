package com.group7.straytostay.dao;

/**
 * Factory providing DAO instances to the Service layer.
 * Uses volatile fields with setters so unit tests can inject mock DAOs cleanly.
 */
public final class DaoFactory {

    // Default PostgreSQL implementations; volatile ensures thread-safe test overrides
    private static volatile PetDao petDao = new PetDaoImpl();
    private static volatile PetPhotoDao petPhotoDao = new PetPhotoDaoImpl();
    private static volatile InquiryDao inquiryDao = new InquiryDaoImpl();

    private DaoFactory() {
        // Prevent instantiation
    }

    // --- PetDao ---

    public static PetDao getPetDao() {
        return petDao;
    }

    public static void setPetDao(PetDao mockPetDao) {
        petDao = mockPetDao;
    }

    // --- PetPhotoDao ---

    public static PetPhotoDao getPetPhotoDao() {
        return petPhotoDao;
    }

    public static void setPetPhotoDao(PetPhotoDao mockPetPhotoDao) {
        petPhotoDao = mockPetPhotoDao;
    }

    // --- InquiryDao ---

    public static InquiryDao getInquiryDao() {
        return inquiryDao;
    }

    public static void setInquiryDao(InquiryDao mockInquiryDao) {
        inquiryDao = mockInquiryDao;
    }
}
