package com.group7.straytostay.service;

import com.group7.straytostay.dao.DaoFactory;
import com.group7.straytostay.dao.PetPhotoDao;
import com.group7.straytostay.model.PetPhoto;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Handles validation, disk storage, and metadata persistence for uploaded pet photos.
 * Never trusts client-provided filenames; generates UUID stored_name values per schema rules.
 */
public class PhotoService {

    // Allowed image MIME types mapped to safe file extensions
    private static final Map<String, String> ALLOWED_MIME_TYPES = Map.of(
            "image/jpeg", ".jpg",
            "image/png", ".png",
            "image/webp", ".webp"
    );

    // 5 MB max upload size per photo
    private static final long MAX_FILE_SIZE_BYTES = 5L * 1024 * 1024;

    private final PetPhotoDao petPhotoDao;
    private final Path uploadDirectory;

    /**
     * Initializes PhotoService with DaoFactory and configurable upload path (env UPLOAD_DIR or local fallback).
     */
    public PhotoService() {
        this(DaoFactory.petPhotoDao(), uploadDirectoryFromEnv());
    }

    /** Used by tests to pass a mock DAO and a temporary folder. */
    public PhotoService(PetPhotoDao petPhotoDao, Path uploadDirectory) {
        this.petPhotoDao = petPhotoDao;
        this.uploadDirectory = uploadDirectory;
    }

    private static Path uploadDirectoryFromEnv() {
        String configuredDir = System.getenv("UPLOAD_DIR");
        return Paths.get((configuredDir != null && !configuredDir.isBlank()) ? configuredDir : "uploads/pets");
    }

    /**
     * Validates an uploaded multipart Part, writes it to disk with a UUID filename,
     * and inserts its metadata into 'pet_photos'. Returns null if no file was selected.
     */
    public PetPhoto savePhoto(long petId, Part filePart, boolean isPrimary) throws IOException {
        // Ignore empty file inputs when photo upload is optional
        if (filePart == null || filePart.getSize() == 0) {
            return null;
        }

        String extension = validate(filePart);
        String contentType = filePart.getContentType();

        // Ensure target directory exists on disk
        Files.createDirectories(uploadDirectory);

        // Generate collision-proof server filename (never trust user-supplied filename)
        String storedName = UUID.randomUUID() + extension;
        Path destination = uploadDirectory.resolve(storedName);

        try (InputStream input = filePart.getInputStream()) {
            Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
        }

        // If marked as primary, clear existing primary flag on older photos for this pet
        if (isPrimary) {
            petPhotoDao.clearPrimaryForPet(petId);
        }

        PetPhoto photoMetadata = new PetPhoto(
                null,
                petId,
                storedName,
                contentType.toLowerCase(),
                filePart.getSize(),
                isPrimary,
                null
        );

        return petPhotoDao.insert(photoMetadata);
    }

    /**
     * Checks size and type without saving anything, so a bad photo can be rejected
     * before the pet is created. Returns the file extension to use, or null when no file was chosen.
     */
    public String validate(Part filePart) {
        if (filePart == null || filePart.getSize() == 0) {
            return null;
        }
        if (filePart.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Photo size must not exceed 5 MB.");
        }
        String contentType = filePart.getContentType();
        String extension = contentType != null ? ALLOWED_MIME_TYPES.get(contentType.toLowerCase()) : null;
        if (extension == null) {
            throw new ServiceException(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Unsupported image format. Only JPEG, PNG, and WebP are allowed."
            );
        }
        return extension;
    }

    /**
     * Retrieves all photos associated with a pet, primary first.
     */
    public List<PetPhoto> getPhotosForPet(long petId) {
        return petPhotoDao.findByPetId(petId);
    }
}
