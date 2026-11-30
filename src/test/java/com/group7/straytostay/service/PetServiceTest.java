package com.group7.straytostay.service;

import com.group7.straytostay.dao.PetDao;
import com.group7.straytostay.model.PageResult;
import com.group7.straytostay.model.Pet;
import com.group7.straytostay.model.PetSearchCriteria;
import com.group7.straytostay.model.PetStatus;
import com.group7.straytostay.model.Species;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PetServiceTest {

    private final PetDao dao = mock(PetDao.class);
    private final PetService service = new PetService(dao);

    private static Pet pet(long shelterId) {
        return Pet.builder().id(10L).shelterId(shelterId).name("Luna").species(Species.CAT).build();
    }

    @Test
    void searchReturnsItemsAndTotal() {
        PetSearchCriteria c = new PetSearchCriteria();
        c.setPage(2);
        when(dao.search(c)).thenReturn(List.of(pet(1)));
        when(dao.countSearch(c)).thenReturn(25);

        PageResult<Pet> page = service.search(c);

        assertEquals(1, page.getItems().size());
        assertEquals(25, page.getTotal());
        assertEquals(3, page.getTotalPages());
    }

    @Test
    void staffWithoutShelterIsForbidden() {
        when(dao.findShelterIdByOwnerUserId(7)).thenReturn(Optional.empty());
        ServiceException e = assertThrows(ServiceException.class, () -> service.getShelterIdForUser(7));
        assertEquals(403, e.getStatusCode());
    }

    @Test
    void createIgnoresIdAndStatusFromTheForm() {
        when(dao.insert(any())).thenAnswer(inv -> inv.getArgument(0));
        Pet draft = pet(1).toBuilder().status(PetStatus.ADOPTED).build();

        service.createPet(draft, 1);

        ArgumentCaptor<Pet> saved = ArgumentCaptor.forClass(Pet.class);
        verify(dao).insert(saved.capture());
        assertNull(saved.getValue().getId());
        assertEquals(PetStatus.AVAILABLE, saved.getValue().getStatus());
    }

    @Test
    void anotherSheltersPetCannotBeOpenedOrChanged() {
        when(dao.findById(10L)).thenReturn(Optional.of(pet(2)));

        assertEquals(403, assertThrows(ServiceException.class, () -> service.getOwnedPet(10, 1)).getStatusCode());
        assertThrows(ServiceException.class, () -> service.updatePet(pet(1), 1));
        assertThrows(ServiceException.class, () -> service.updatePetStatus(10, PetStatus.ADOPTED, 1));
        verify(dao, never()).update(any());
        verify(dao, never()).updateStatus(10L, PetStatus.ADOPTED);
    }

    @Test
    void updateKeepsTheSavedStatus() {
        when(dao.findById(10L)).thenReturn(Optional.of(pet(1).toBuilder().status(PetStatus.PENDING).build()));
        when(dao.update(any())).thenReturn(true);

        service.updatePet(pet(1).toBuilder().status(PetStatus.ADOPTED).build(), 1);

        ArgumentCaptor<Pet> saved = ArgumentCaptor.forClass(Pet.class);
        verify(dao).update(saved.capture());
        assertEquals(PetStatus.PENDING, saved.getValue().getStatus());
    }

    @Test
    void missingPetIsNotFound() {
        when(dao.findById(99L)).thenReturn(Optional.empty());
        assertEquals(404, assertThrows(ServiceException.class, () -> service.getOwnedPet(99, 1)).getStatusCode());
    }

    @Test
    void ownerCanChangeStatus() {
        when(dao.findById(10L)).thenReturn(Optional.of(pet(1)));
        when(dao.updateStatus(10L, PetStatus.ADOPTED)).thenReturn(true);
        service.updatePetStatus(10, PetStatus.ADOPTED, 1);
        verify(dao).updateStatus(10L, PetStatus.ADOPTED);
    }
}
