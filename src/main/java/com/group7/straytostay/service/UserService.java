package com.group7.straytostay.service;

import com.group7.straytostay.dao.DaoFactory;
import com.group7.straytostay.dao.UserDao;
import com.group7.straytostay.model.Role;
import com.group7.straytostay.model.User;
import com.group7.straytostay.util.PasswordHasher;

import java.util.Locale;
import java.util.Optional;

/**
 * Registration and login rules. Knows nothing about HTTP.
 */
public class UserService {

    /** Checked when the email is unknown, so both cases take about the same time. */
    private static final String DUMMY_HASH = PasswordHasher.hash("no-such-user-1");

    private final UserDao userDao;

    public UserService() {
        this(DaoFactory.userDao());
    }

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * Creates an account. Shelter staff also get their shelter.
     *
     * @throws com.group7.straytostay.dao.DuplicateEmailException if the email is already registered
     */
    public User register(String email, String password, String fullName, Role role,
                         String shelterName, String city) {
        if (role != Role.ADOPTER && role != Role.SHELTER_STAFF) {
            throw new IllegalArgumentException("this role cannot be chosen at registration");
        }
        if (role == Role.SHELTER_STAFF && (shelterName == null || shelterName.isBlank())) {
            throw new IllegalArgumentException("shelter staff need a shelter name");
        }
        User user = new User(null, normalize(email), PasswordHasher.hash(password), fullName, role,
                city, null, true);
        return role == Role.SHELTER_STAFF
                ? userDao.insertWithShelter(user, shelterName, city)
                : userDao.insert(user);
    }

    /** The user if the email and password match an active account, without the password hash. */
    public Optional<User> authenticate(String email, String password) {
        Optional<User> found = email == null ? Optional.empty() : userDao.findByEmail(normalize(email));
        String hash = found.map(User::getPasswordHash).orElse(DUMMY_HASH);
        boolean matches = PasswordHasher.verify(password, hash);
        return found.filter(u -> matches && u.isActive()).map(User::withoutPassword);
    }

    private static String normalize(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
