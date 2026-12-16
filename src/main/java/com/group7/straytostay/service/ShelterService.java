package com.group7.straytostay.service;

import com.group7.straytostay.dao.DaoFactory;
import com.group7.straytostay.dao.ShelterDao;
import com.group7.straytostay.model.Shelter;
import com.group7.straytostay.model.User;

import jakarta.servlet.http.HttpServletResponse;

import java.util.Optional;

public class ShelterService {

    private final ShelterDao shelterDao;

    public ShelterService() {
        this(DaoFactory.shelterDao());
    }

    public ShelterService(ShelterDao shelterDao) {
        this.shelterDao = shelterDao;
    }

    public Optional<Shelter> findById(long id) {
        return shelterDao.findById(id);
    }

    public Optional<Shelter> findByOwner(long userId) {
        return shelterDao.findByOwner(userId);
    }

    public boolean isOwner(User user, long shelterId) {
        if (user == null || user.getId() == null || !user.isShelterStaff()) {
            return false;
        }
        return shelterDao.findById(shelterId)
                .map(s -> s.getOwnerUserId() == user.getId())
                .orElse(false);
    }

    public Shelter updateProfile(long ownerUserId, String name, String description, String email, String phone,
            String addressLine, String postalCode, String city, String province,
            String website, String hours) {
        Shelter existing = shelterDao.findByOwner(ownerUserId)
                .orElseThrow(() -> new ServiceException(
                        HttpServletResponse.SC_FORBIDDEN,
                        "No shelter profile is linked to your account."));

        String cleanName = trimToNull(name);
        if (cleanName == null) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Shelter name is required.");
        }

        Shelter updated = new Shelter(
                existing.getId(),
                existing.getOwnerUserId(),
                cleanName,
                trimToNull(description),
                trimToNull(email),
                trimToNull(phone),
                trimToNull(addressLine),
                trimToNull(postalCode),
                trimToNull(city),
                trimToNull(province),
                trimToNull(website),
                trimToNull(hours));

        if (!shelterDao.update(updated)) {
            throw new ServiceException(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Failed to update shelter profile.");
        }
        return updated;
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
