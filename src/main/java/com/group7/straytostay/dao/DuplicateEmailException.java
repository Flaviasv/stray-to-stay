package com.group7.straytostay.dao;

/** The email breaks the UNIQUE constraint on users.email. */
public class DuplicateEmailException extends DaoException {

    public DuplicateEmailException(Throwable cause) {
        super("email is already registered", cause);
    }
}
