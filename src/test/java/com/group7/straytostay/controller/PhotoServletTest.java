package com.group7.straytostay.controller;

import com.group7.straytostay.model.PetPhoto;
import com.group7.straytostay.service.PhotoService;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PhotoServletTest {

    private static final String NAME = "4af2a0c5-bb8f-431b-9a8f-69a66f8f4d71.png";

    @TempDir
    Path dir;

    private final HttpServletRequest req = mock(HttpServletRequest.class);
    private final HttpServletResponse resp = mock(HttpServletResponse.class);
    private final PhotoService service = mock(PhotoService.class);
    private final PhotoServlet servlet = new PhotoServlet() {
        @Override
        PhotoService photos() {
            return service;
        }
    };

    @Test
    void onlyServerGeneratedNamesAreAccepted() {
        assertEquals(NAME, PhotoServlet.storedName("/" + NAME));
        assertNull(PhotoServlet.storedName(null));
        assertNull(PhotoServlet.storedName("/"));
        assertNull(PhotoServlet.storedName("/../../etc/passwd"));
        assertNull(PhotoServlet.storedName("/" + NAME.replace(".png", ".jsp")));
        assertNull(PhotoServlet.storedName("/" + NAME + "/x"));
        assertNull(PhotoServlet.storedName("/" + NAME.toUpperCase()));
    }

    @Test
    void badNameIsNotFoundWithoutTouchingTheDatabase() throws Exception {
        when(req.getPathInfo()).thenReturn("/../web.xml");
        servlet.doGet(req, resp);
        verify(resp).sendError(404);
        verify(service, never()).findByStoredName(anyString());
    }

    @Test
    void unknownPhotoIsNotFound() throws Exception {
        when(req.getPathInfo()).thenReturn("/" + NAME);
        when(service.findByStoredName(NAME)).thenReturn(Optional.empty());
        servlet.doGet(req, resp);
        verify(resp).sendError(404);
    }

    @Test
    void photoMissingOnDiskIsNotFound() throws Exception {
        PetPhoto photo = new PetPhoto(1L, 2L, NAME, "image/png", 3, true, null);
        when(req.getPathInfo()).thenReturn("/" + NAME);
        when(service.findByStoredName(NAME)).thenReturn(Optional.of(photo));
        when(service.fileFor(any())).thenReturn(Optional.empty());
        servlet.doGet(req, resp);
        verify(resp).sendError(404);
    }

    @Test
    void photoIsStreamedWithItsTypeAndCacheHeaders() throws Exception {
        byte[] bytes = {1, 2, 3, 4};
        Path file = Files.write(dir.resolve(NAME), bytes);
        PetPhoto photo = new PetPhoto(1L, 2L, NAME, "image/png", 4, true, null);
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        when(req.getPathInfo()).thenReturn("/" + NAME);
        when(service.findByStoredName(NAME)).thenReturn(Optional.of(photo));
        when(service.fileFor(photo)).thenReturn(Optional.of(file));
        when(resp.getOutputStream()).thenReturn(new ServletOutputStream() {
            @Override public boolean isReady() { return true; }
            @Override public void setWriteListener(WriteListener l) { }
            @Override public void write(int b) { body.write(b); }
        });

        servlet.doGet(req, resp);

        verify(resp).setContentType("image/png");
        verify(resp).setContentLengthLong(4);
        verify(resp).setHeader("Cache-Control", "public, max-age=86400");
        verify(resp).setHeader("X-Content-Type-Options", "nosniff");
        assertArrayEquals(bytes, body.toByteArray());
    }
}
