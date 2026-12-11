package com.group7.straytostay.service;

import com.group7.straytostay.dao.ShelterDao;
import com.group7.straytostay.model.Shelter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ShelterServiceTest {

    private ShelterDao shelters;
    private ShelterService service;

    @BeforeEach
    void setUp() {
        shelters = mock(ShelterDao.class);
        service = new ShelterService(shelters);
    }

    @Test
    void ownerCanUpdateAddressAndHours() {
        Shelter existing = new Shelter(1L, 50L, "Old Name", null, null, null,
                "100 Old St", "K1A 0A1", "Ottawa", "ON", null, null);
        when(shelters.findByOwner(50L)).thenReturn(Optional.of(existing));
        when(shelters.update(any(Shelter.class))).thenReturn(true);

        Shelter result = service.updateProfile(50L, " Ottawa Shelter ", "Desc", "a@b.ca", "613-555-0100",
                " 200 New St ", "K1P 1J1", "Ottawa", "ON", "https://example.org", " Mon-Fri 9-5 ");

        ArgumentCaptor<Shelter> captor = ArgumentCaptor.forClass(Shelter.class);
        verify(shelters).update(captor.capture());
        assertEquals(1L, captor.getValue().getId());
        assertEquals(50L, captor.getValue().getOwnerUserId());
        assertEquals("200 New St", captor.getValue().getAddressLine());
        assertEquals("Mon-Fri 9-5", captor.getValue().getHours());
        assertEquals("Ottawa Shelter", result.getName());
    }

    @Test
    void blankNameIsRejectedWith400() {
        Shelter existing = new Shelter(1L, 50L, "Ottawa Shelter", null, null, null,
                null, null, null, null, null, null);
        when(shelters.findByOwner(50L)).thenReturn(Optional.of(existing));

        ServiceException ex = assertThrows(ServiceException.class, () ->
                service.updateProfile(50L, "   ", null, null, null, null, null, null, null, null, "9-5"));

        assertEquals(400, ex.getStatusCode());
        verify(shelters, never()).update(any(Shelter.class));
    }

    @Test
    void userWithoutShelterGets403() {
        when(shelters.findByOwner(99L)).thenReturn(Optional.empty());

        ServiceException ex = assertThrows(ServiceException.class, () ->
                service.updateProfile(99L, "Name", null, null, null, null, null, null, null, null, "9-5"));

        assertEquals(403, ex.getStatusCode());
        verify(shelters, never()).update(any(Shelter.class));
    }
}
