package com.group7.straytostay.controller;

import com.group7.straytostay.model.PetPhoto;
import com.group7.straytostay.service.PhotoService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * GET /photos/{storedName} — returns one uploaded pet photo.
 *
 * Only files recorded in pet_photos are served, and the name must look like one the server
 * generated (a UUID plus .jpg, .png or .webp), so no other file on disk can be reached.
 * Stored names never change, so browsers may cache a photo for a day.
 */
@WebServlet("/photos/*")
public class PhotoServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String name = storedName(req.getPathInfo());
        Optional<PetPhoto> photo = name == null ? Optional.empty() : photos().findByStoredName(name);
        Optional<Path> file = photo.flatMap(p -> photos().fileFor(p));
        if (file.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        resp.setContentType(photo.get().getContentType());
        resp.setContentLengthLong(Files.size(file.get()));
        resp.setHeader("Cache-Control", "public, max-age=86400");
        resp.setHeader("X-Content-Type-Options", "nosniff");
        try (OutputStream out = resp.getOutputStream()) {
            Files.copy(file.get(), out);
        }
    }

    /** The file name after /photos/, or null when it is missing or not a server-generated name. */
    static String storedName(String pathInfo) {
        if (pathInfo == null || pathInfo.length() < 2) {
            return null;
        }
        String name = pathInfo.substring(1);
        return PhotoService.isStoredName(name) ? name : null;
    }

    /** Kept in its own method so tests can replace it. */
    PhotoService photos() {
        return new PhotoService();
    }
}
