package com.group7.straytostay.service;

import com.group7.straytostay.dao.PetPhotoDao;
import com.group7.straytostay.model.PetPhoto;
import jakarta.servlet.http.Part;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PhotoServiceTest {

    @TempDir
    Path dir;

    private final PetPhotoDao dao = mock(PetPhotoDao.class);

    private static Part part(String type, long size) throws Exception {
        Part p = mock(Part.class);
        when(p.getContentType()).thenReturn(type);
        when(p.getSize()).thenReturn(size);
        when(p.getInputStream()).thenReturn(new ByteArrayInputStream(new byte[] {1, 2, 3}));
        return p;
    }

    @Test
    void noFileIsFine() throws Exception {
        PhotoService service = new PhotoService(dao, dir);
        assertNull(service.validate(null));
        assertNull(service.savePhoto(1, part("image/png", 0), true));
        verify(dao, never()).insert(any());
    }

    @Test
    void wrongTypeAndTooBigAreRejected() throws Exception {
        PhotoService service = new PhotoService(dao, dir);
        assertEquals(400, assertThrows(ServiceException.class,
                () -> service.validate(part("application/x-msdownload", 10))).getStatusCode());
        assertEquals(400, assertThrows(ServiceException.class,
                () -> service.validate(part("image/png", 6L * 1024 * 1024))).getStatusCode());
    }

    @Test
    void photoIsStoredUnderAGeneratedName() throws Exception {
        when(dao.insert(any())).thenAnswer(inv -> inv.getArgument(0));
        PhotoService service = new PhotoService(dao, dir);

        String stored = service.savePhoto(1, part("image/png", 3), true).getStoredName();

        assertTrue(stored.matches("[0-9a-f-]{36}\\.png"));
        assertTrue(Files.exists(dir.resolve(stored)));
        verify(dao).clearPrimaryForPet(1);
    }

    @Test
    void storedNamesAreRecognised() {
        assertTrue(PhotoService.isStoredName("4af2a0c5-bb8f-431b-9a8f-69a66f8f4d71.webp"));
        assertFalse(PhotoService.isStoredName("photo.png"));
        assertFalse(PhotoService.isStoredName("../4af2a0c5-bb8f-431b-9a8f-69a66f8f4d71.png"));
        assertFalse(PhotoService.isStoredName(null));
    }

    @Test
    void lookupSkipsTheDatabaseForBadNames() {
        PhotoService service = new PhotoService(dao, dir);
        assertTrue(service.findByStoredName("../../etc/passwd").isEmpty());
        verify(dao, never()).findByStoredName(any());
    }

    @Test
    void fileIsFoundOnlyInsideTheUploadFolder() throws Exception {
        PhotoService service = new PhotoService(dao, dir);
        String name = "4af2a0c5-bb8f-431b-9a8f-69a66f8f4d71.png";
        PetPhoto photo = new PetPhoto(1L, 2L, name, "image/png", 3, true, null);
        assertTrue(service.fileFor(photo).isEmpty());
        Files.write(dir.resolve(name), new byte[] {1, 2, 3});
        assertEquals(dir.resolve(name).toAbsolutePath().normalize(), service.fileFor(photo).get());
    }
}

