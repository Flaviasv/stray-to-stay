package com.group7.straytostay.service;

import com.group7.straytostay.dao.DaoException;
import com.group7.straytostay.dao.InquiryDao;
import com.group7.straytostay.dao.PetDao;
import com.group7.straytostay.model.Inquiry;
import com.group7.straytostay.model.InquiryStatus;
import com.group7.straytostay.model.InquiryType;
import com.group7.straytostay.model.ListingType;
import com.group7.straytostay.model.Pet;
import com.group7.straytostay.model.PetStatus;
import com.group7.straytostay.model.Species;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class InquiryServiceTest {

    private final InquiryDao inquiries = mock(InquiryDao.class);
    private final PetDao pets = mock(PetDao.class);
    private final InquiryService service = new InquiryService(inquiries, pets);

    private static Pet pet(long shelterId, PetStatus status, ListingType type) {
        return Pet.builder().id(10L).shelterId(shelterId).name("Luna").species(Species.CAT)
                .status(status).listingType(type).build();
    }

    @BeforeEach
    void setUp() {
        when(pets.findById(10L)).thenReturn(Optional.of(pet(1, PetStatus.AVAILABLE, ListingType.ADOPTION)));
        when(pets.findShelterIdByOwnerUserId(50L)).thenReturn(Optional.of(1L));
        when(pets.findShelterIdByOwnerUserId(60L)).thenReturn(Optional.of(2L));
    }

    private static int status(Runnable call) {
        return assertThrows(ServiceException.class, call::run).getStatusCode();
    }

    @Test
    void validInquiryIsSavedAsNew() {
        when(inquiries.insert(any())).thenAnswer(inv -> inv.getArgument(0));
        Inquiry saved = service.submitInquiry(10, 5, InquiryType.ADOPTION, "  I have a big garden.  ");
        assertEquals(InquiryStatus.NEW, saved.getStatus());
        assertEquals("I have a big garden.", saved.getMessage());
    }

    @Test
    void messageAndTypeAreRequired() {
        assertEquals(400, status(() -> service.submitInquiry(10, 5, InquiryType.ADOPTION, " ")));
        assertEquals(400, status(() -> service.submitInquiry(10, 5, null, "Hi")));
        verify(inquiries, never()).insert(any());
    }

    @Test
    void petMustBeAvailableAndListedForThatType() {
        assertEquals(400, status(() -> service.submitInquiry(10, 5, InquiryType.FOSTER, "Hi")));
        when(pets.findById(10L)).thenReturn(Optional.of(pet(1, PetStatus.ADOPTED, ListingType.BOTH)));
        assertEquals(409, status(() -> service.submitInquiry(10, 5, InquiryType.FOSTER, "Hi")));
        when(pets.findById(10L)).thenReturn(Optional.empty());
        assertEquals(404, status(() -> service.submitInquiry(10, 5, InquiryType.ADOPTION, "Hi")));
    }

    @Test
    void secondInquiryForTheSamePetIsAConflict() {
        when(inquiries.insert(any())).thenThrow(new DaoException("duplicate", "23505", null));
        assertEquals(409, status(() -> service.submitInquiry(10, 5, InquiryType.ADOPTION, "Hi")));
    }

    @Test
    void onlyTheOwningShelterCanChangeTheStatus() {
        when(inquiries.findById(3L)).thenReturn(Optional.of(
                new Inquiry(3L, 10L, 5L, "Hi", InquiryType.ADOPTION, InquiryStatus.NEW, null)));
        when(inquiries.updateStatus(3L, InquiryStatus.READ)).thenReturn(true);

        assertEquals(403, status(() -> service.updateInquiryStatus(3, InquiryStatus.READ, 60)));
        verify(inquiries, never()).updateStatus(3L, InquiryStatus.READ);

        service.updateInquiryStatus(3, InquiryStatus.READ, 50);
        verify(inquiries).updateStatus(3L, InquiryStatus.READ);
    }

    @Test
    void staffCannotListAnotherSheltersApplications() {
        assertEquals(403, status(() -> service.getInquiriesForPet(10, 60)));
    }

        @Test
    void owningShelterCanApproveOrDenyInquiry() {
        when(inquiries.findById(3L)).thenReturn(Optional.of(
                new Inquiry(3L, 10L, 5L, "Hi", InquiryType.ADOPTION, InquiryStatus.READ, null)));
        when(inquiries.updateStatus(3L, InquiryStatus.APPROVED)).thenReturn(true);

        when(inquiries.findById(4L)).thenReturn(Optional.of(
                new Inquiry(4L, 10L, 6L, "Hi", InquiryType.ADOPTION, InquiryStatus.REPLIED, null)));
        when(inquiries.updateStatus(4L, InquiryStatus.DENIED)).thenReturn(true);

        service.updateInquiryStatus(3, InquiryStatus.APPROVED, 50);
        service.updateInquiryStatus(4, InquiryStatus.DENIED, 50);

        verify(inquiries).updateStatus(3L, InquiryStatus.APPROVED);
        verify(inquiries).updateStatus(4L, InquiryStatus.DENIED);
    }

    @Test
    void nonOwningShelterCannotApproveOrDenyInquiry() {
        when(inquiries.findById(3L)).thenReturn(Optional.of(
                new Inquiry(3L, 10L, 5L, "Hi", InquiryType.ADOPTION, InquiryStatus.READ, null)));

        assertEquals(403, status(() -> service.updateInquiryStatus(3, InquiryStatus.APPROVED, 60)));
        assertEquals(403, status(() -> service.updateInquiryStatus(3, InquiryStatus.DENIED, 60)));
        verify(inquiries, never()).updateStatus(any(Long.class), any(InquiryStatus.class));
    }

    @Test
    void decidedInquiryCannotChangeOutcome() {
        when(inquiries.findById(3L)).thenReturn(Optional.of(
                new Inquiry(3L, 10L, 5L, "Hi", InquiryType.ADOPTION, InquiryStatus.APPROVED, null)));
        when(inquiries.findById(4L)).thenReturn(Optional.of(
                new Inquiry(4L, 10L, 6L, "Hi", InquiryType.ADOPTION, InquiryStatus.DENIED, null)));

        assertEquals(409, status(() -> service.updateInquiryStatus(3, InquiryStatus.DENIED, 50)));
        assertEquals(409, status(() -> service.updateInquiryStatus(3, InquiryStatus.READ, 50)));
        assertEquals(409, status(() -> service.updateInquiryStatus(4, InquiryStatus.APPROVED, 50)));
        verify(inquiries, never()).updateStatus(any(Long.class), any(InquiryStatus.class));
    }

    @Test
    void nullStatusIsRejected() {
        assertEquals(400, status(() -> service.updateInquiryStatus(3, null, 50)));
        verify(inquiries, never()).updateStatus(any(Long.class), any(InquiryStatus.class));
    }
}
