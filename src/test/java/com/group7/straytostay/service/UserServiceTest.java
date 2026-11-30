package com.group7.straytostay.service;

import com.group7.straytostay.dao.UserDao;
import com.group7.straytostay.model.Role;
import com.group7.straytostay.model.User;
import com.group7.straytostay.util.PasswordHasher;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class UserServiceTest {

    private static final String HASH = PasswordHasher.hash("Password1");

    private final UserDao dao = mock(UserDao.class);
    private final UserService service = new UserService(dao);

    private void store(boolean active) {
        when(dao.findByEmail("ana@example.com")).thenReturn(Optional.of(
                new User(5L, "ana@example.com", HASH, "Ana", Role.ADOPTER, null, null, active)));
    }

    @Test
    void registerHashesPasswordAndLowersEmail() {
        service.register(" Ana@Example.com ", "Password1", "Ana", Role.ADOPTER, null, null);

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(dao).insert(saved.capture());
        assertEquals("ana@example.com", saved.getValue().getEmail());
        assertTrue(PasswordHasher.verify("Password1", saved.getValue().getPasswordHash()));
        assertTrue(saved.getValue().isActive());
    }

    @Test
    void staffAreSavedWithTheirShelter() {
        service.register("s@example.com", "Password1", "Sam", Role.SHELTER_STAFF, "Happy Paws", "Ottawa");
        verify(dao).insertWithShelter(any(), eq("Happy Paws"), eq("Ottawa"));
        verify(dao, never()).insert(any());
    }

    @Test
    void adminCannotBeRegistered() {
        assertThrows(IllegalArgumentException.class,
                () -> service.register("x@example.com", "Password1", "X", Role.ADMIN, null, null));
        verifyNoInteractions(dao);
    }

    @Test
    void staffNeedAShelterName() {
        assertThrows(IllegalArgumentException.class,
                () -> service.register("x@example.com", "Password1", "X", Role.SHELTER_STAFF, " ", "Ottawa"));
    }

    @Test
    void correctPasswordReturnsUserWithoutHash() {
        store(true);
        Optional<User> user = service.authenticate("ANA@example.com", "Password1");
        assertTrue(user.isPresent());
        assertNull(user.get().getPasswordHash());
    }

    @Test
    void wrongUnknownOrMissingValuesFail() {
        store(true);
        assertTrue(service.authenticate("ana@example.com", "Password2").isEmpty());
        assertTrue(service.authenticate("nobody@example.com", "Password1").isEmpty());
        assertTrue(service.authenticate("ana@example.com", null).isEmpty());
        assertTrue(service.authenticate(null, null).isEmpty());
    }

    @Test
    void veryLongPasswordFailsWithoutAnError() {
        store(true);
        assertTrue(service.authenticate("ana@example.com", "a1".repeat(200)).isEmpty());
    }

    @Test
    void inactiveAccountCannotLogIn() {
        store(false);
        assertTrue(service.authenticate("ana@example.com", "Password1").isEmpty());
    }
}
