package com.group7.straytostay.controller;

import com.group7.straytostay.model.Role;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegisterServletTest {

    private static Set<String> errors(Role role, String shelterName, String city) {
        return RegisterServlet.validate("a@example.com", "Password1", "Ana", role, shelterName, city).keySet();
    }

    @Test
    void validFormsHaveNoErrors() {
        assertTrue(errors(Role.ADOPTER, null, null).isEmpty());
        assertTrue(errors(Role.SHELTER_STAFF, "Happy Paws", "Ottawa").isEmpty());
    }

    @Test
    void emptyFormReportsEveryField() {
        assertEquals(Set.of("fullName", "email", "password", "role"),
                RegisterServlet.validate(null, null, null, null, null, null).keySet());
    }

    @Test
    void adminRoleIsRejected() {
        assertEquals(Set.of("role"), errors(Role.ADMIN, null, null));
    }

    @Test
    void staffNeedShelterNameAndCity() {
        assertEquals(Set.of("shelterName", "city"), errors(Role.SHELTER_STAFF, null, null));
    }
}
