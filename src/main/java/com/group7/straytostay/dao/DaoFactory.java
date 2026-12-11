package com.group7.straytostay.dao;

/**
 * Creates the DAO implementations. Tests can replace them with mocks through
 * the
 * set methods; production code never calls those.
 */
public final class DaoFactory {

    private static volatile PetDao petDao;
    private static volatile ShelterDao shelterDao;
    private static volatile UserDao userDao;
    private static volatile InquiryDao inquiryDao;
    private static volatile PetPhotoDao petPhotoDao;
    private static volatile ReviewDao reviewDao;

    private DaoFactory() {
    }

    public static PetDao petDao() {
        if (petDao == null) {
            petDao = new PetDaoImpl();
        }
        return petDao;
    }

    public static ShelterDao shelterDao() {
        if (shelterDao == null) {
            shelterDao = new ShelterDaoImpl();
        }
        return shelterDao;
    }

    public static UserDao userDao() {
        if (userDao == null) {
            userDao = new UserDaoImpl();
        }
        return userDao;
    }

    public static InquiryDao inquiryDao() {
        if (inquiryDao == null) {
            inquiryDao = new InquiryDaoImpl();
        }
        return inquiryDao;
    }

    public static PetPhotoDao petPhotoDao() {
        if (petPhotoDao == null) {
            petPhotoDao = new PetPhotoDaoImpl();
        }
        return petPhotoDao;
    }

    public static ReviewDao reviewDao() {
        if (reviewDao == null) {
            reviewDao = new ReviewDaoImpl();
        }
        return reviewDao;
    }

    public static void setInquiryDao(InquiryDao dao) {
        inquiryDao = dao;
    }

    public static void setPetPhotoDao(PetPhotoDao dao) {
        petPhotoDao = dao;
    }

    public static void setPetDao(PetDao dao) {
        petDao = dao;
    }

    public static void setShelterDao(ShelterDao dao) {
        shelterDao = dao;
    }

    public static void setUserDao(UserDao dao) {
        userDao = dao;
    }

    public static void setReviewDao(ReviewDao dao) {
        reviewDao = dao;
    }

    public static void reset() {
        petDao = null;
        shelterDao = null;
        userDao = null;
        inquiryDao = null;
        petPhotoDao = null;
        reviewDao = null;
    }
}
