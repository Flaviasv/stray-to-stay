package com.group7.straytostay.dao;

import com.group7.straytostay.model.User;

import java.util.Optional;

public interface UserDao {

    Optional<User> findById(long id);

    /** The email must already be lower case. */
    Optional<User> findByEmail(String email);

    /** @throws DuplicateEmailException if the email is already registered */
    User insert(User user);

    /**
     * Saves a staff account and its shelter in one transaction, so there is never a staff
     * account without a shelter.
     *
     * @throws DuplicateEmailException if the email is already registered
     */
    User insertWithShelter(User user, String shelterName, String shelterCity);
}
