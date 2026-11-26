package com.group7.straytostay.controller;

import com.group7.straytostay.model.ListingType;
import com.group7.straytostay.model.Pet;
import com.group7.straytostay.model.PetStatus;
import com.group7.straytostay.model.Sex;
import com.group7.straytostay.model.Size;
import com.group7.straytostay.model.Species;
import com.group7.straytostay.model.User;
import com.group7.straytostay.service.PetService;
import com.group7.straytostay.service.PhotoService;
import com.group7.straytostay.service.ServiceException;
import com.group7.straytostay.util.SessionKeys;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;

/**
 * Handles shelter staff listing management endpoints:
 * - GET/POST /shelter/pets/add
 * - GET/POST /shelter/pets/edit
 * - GET/POST /shelter/pets/status
 */
@WebServlet(urlPatterns = {
        "/shelter/pets/add",
        "/shelter/pets/edit",
        "/shelter/pets/status"
})
@MultipartConfig(fileSizeThreshold = 1024 * 1024, // 1 MB memory threshold before flushing to disk
        maxFileSize = 5 * 1024 * 1024, // 5 MB max single photo size
        maxRequestSize = 15 * 1024 * 1024 // 15 MB max total multipart request
)
public class ShelterPetServlet extends HttpServlet {

    private final PetService petService = new PetService();
    private final PhotoService photoService = new PhotoService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            // Verify user is logged in as SHELTER_STAFF and resolve their shelterId
            long shelterId = requireShelterId(req);
            String path = req.getServletPath();

            switch (path) {
                case "/shelter/pets/add" -> {
                    // Forward to the create-pet JSP form
                    req.getRequestDispatcher("/WEB-INF/views/shelter-pet-add.jsp").forward(req, resp);
                }
                case "/shelter/pets/edit" -> {
                    // Load existing pet (verifying shelter ownership) and forward to edit JSP
                    long petId = parseRequiredLong(req.getParameter("id"), "id");
                    Pet pet = petService.getOwnedPet(petId, shelterId);
                    req.setAttribute("pet", pet);
                    req.setAttribute("photos", photoService.getPhotosForPet(petId));
                    req.getRequestDispatcher("/WEB-INF/views/shelter-pet-edit.jsp").forward(req, resp);
                }
                case "/shelter/pets/status" -> {
                    // Load pet so status update form/confirmation view can display current status
                    long petId = parseRequiredLong(req.getParameter("id"), "id");
                    Pet pet = petService.getOwnedPet(petId, shelterId);
                    req.setAttribute("pet", pet);
                    req.getRequestDispatcher("/WEB-INF/views/shelter-pet-status.jsp").forward(req, resp);
                }
                default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (ServiceException e) {
            handleServiceException(req, resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            long shelterId = requireShelterId(req);
            String path = req.getServletPath();

            switch (path) {
                case "/shelter/pets/add" -> handleAddPost(req, resp, shelterId);
                case "/shelter/pets/edit" -> handleEditPost(req, resp, shelterId);
                case "/shelter/pets/status" -> handleStatusPost(req, resp, shelterId);
                default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (ServiceException e) {
            handleServiceException(req, resp, e);
        }
    }

    /**
     * Processes POST /shelter/pets/add: creates pet listing and saves optional
     * primary photo.
     */
    private void handleAddPost(HttpServletRequest req, HttpServletResponse resp, long shelterId)
            throws ServletException, IOException {
        Pet draftPet = parsePetFromRequest(req, null, shelterId);

        // Check the photo first, so a rejected photo does not leave a listing behind
        Part photoPart = isMultipart(req) ? req.getPart("photo") : null;
        photoService.validate(photoPart);

        Pet createdPet = petService.createPet(draftPet, shelterId);
        photoService.savePhoto(createdPet.getId(), photoPart, true);

        // Post-Redirect-Get (PRG) to avoid duplicate form submissions
        resp.sendRedirect(req.getContextPath() + "/shelter/pets?created=true");
    }

    /**
     * Processes POST /shelter/pets/edit: updates existing pet fields and optional
     * new photo.
     */
    private void handleEditPost(HttpServletRequest req, HttpServletResponse resp, long shelterId)
            throws ServletException, IOException {
        long petId = parseRequiredLong(req.getParameter("id"), "id");
        Pet updatedDraft = parsePetFromRequest(req, petId, shelterId);

        // Check a new photo before changing the listing
        Part photoPart = isMultipart(req) ? req.getPart("photo") : null;
        photoService.validate(photoPart);

        petService.updatePet(updatedDraft, shelterId);
        photoService.savePhoto(petId, photoPart, true);

        resp.sendRedirect(req.getContextPath() + "/shelter/pets?updated=true");
    }

    /**
     * Processes POST /shelter/pets/status: updates animal status (AVAILABLE,
     * PENDING, ADOPTED, etc.).
     */
    private void handleStatusPost(HttpServletRequest req, HttpServletResponse resp, long shelterId)
            throws IOException {
        long petId = parseRequiredLong(req.getParameter("id"), "id");
        String statusParam = req.getParameter("status");

        PetStatus newStatus;
        try {
            newStatus = PetStatus.valueOf(statusParam.trim().toUpperCase());
        } catch (Exception e) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Invalid pet status: " + statusParam);
        }

        petService.updatePetStatus(petId, newStatus, shelterId);
        resp.sendRedirect(req.getContextPath() + "/shelter/pets?statusUpdated=true");
    }

    /**
     * Parses form parameters agreed upon in Pet.java into an immutable Pet
     * instance.
     */
    private Pet parsePetFromRequest(HttpServletRequest req, Long id, long shelterId) {
        String name = trimToNull(req.getParameter("name"));
        Species species = parseEnum(Species.class, req.getParameter("species"), "species", true);
        String breed = trimToNull(req.getParameter("breed"));
        Sex sex = parseEnum(Sex.class, req.getParameter("sex"), "sex", false);
        Integer ageMonths = parseOptionalInt(req.getParameter("ageMonths"), "ageMonths");
        Size size = parseEnum(Size.class, req.getParameter("size"), "size", false);
        String description = trimToNull(req.getParameter("description"));
        String medicalNotes = trimToNull(req.getParameter("medicalNotes"));

        // Standard HTML checkboxes submit "on" or "true" when checked, and null when
        // unchecked
        boolean vaccinated = parseCheckboxBoolean(req.getParameter("vaccinated"));
        boolean neutered = parseCheckboxBoolean(req.getParameter("neutered"));

        // Tri-state booleans ("true" / "false" / blank -> null)
        Boolean goodWithKids = parseTriStateBoolean(req.getParameter("goodWithKids"));
        Boolean goodWithPets = parseTriStateBoolean(req.getParameter("goodWithPets"));

        if (name == null || name.length() > 80) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Pet name must be between 1 and 80 characters.");
        }
        if (ageMonths != null && ageMonths < 0) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Age in months cannot be negative.");
        }

        ListingType listingType = parseEnum(ListingType.class, req.getParameter("listingType"), "listingType", false);

        return Pet.builder()
                .id(id)
                .shelterId(shelterId)
                .name(name)
                .species(species)
                .breed(breed)
                .sex(sex != null ? sex : Sex.UNKNOWN)
                .ageMonths(ageMonths)
                .size(size)
                .description(description)
                .medicalNotes(medicalNotes)
                .vaccinated(vaccinated)
                .neutered(neutered)
                .goodWithKids(goodWithKids)
                .goodWithPets(goodWithPets)
                .listingType(listingType != null ? listingType : ListingType.ADOPTION)
                .build();
    }

    /**
     * Verifies the session holds an authenticated SHELTER_STAFF user and returns
     * their shelterId. AuthFilter already blocks other roles; this is a second check.
     */
    private long requireShelterId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(SessionKeys.USER);
        if (user == null) {
            throw new ServiceException(HttpServletResponse.SC_UNAUTHORIZED,
                    "Please log in to manage shelter listings.");
        }
        if (!user.isShelterStaff()) {
            throw new ServiceException(HttpServletResponse.SC_FORBIDDEN, "Only shelter staff can manage pet listings.");
        }
        return petService.getShelterIdForUser(user.getId());
    }

    // --- Parameter Parsing & Error Helpers ---

    private boolean isMultipart(HttpServletRequest req) {
        String contentType = req.getContentType();
        return contentType != null && contentType.toLowerCase().startsWith("multipart/");
    }

    private String trimToNull(String value) {
        if (value == null)
            return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private long parseRequiredLong(String raw, String fieldName) {
        if (raw == null || raw.isBlank()) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Missing required parameter: " + fieldName);
        }
        try {
            return Long.parseLong(raw.trim());
        } catch (NumberFormatException e) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Invalid numeric parameter: " + fieldName);
        }
    }

    private Integer parseOptionalInt(String raw, String fieldName) {
        String trimmed = trimToNull(raw);
        if (trimmed == null)
            return null;
        try {
            return Integer.parseInt(trimmed);
        } catch (NumberFormatException e) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Invalid integer for: " + fieldName);
        }
    }

    private boolean parseCheckboxBoolean(String raw) {
        if (raw == null)
            return false;
        String val = raw.trim().toLowerCase();
        return "true".equals(val) || "on".equals(val) || "1".equals(val);
    }

    private Boolean parseTriStateBoolean(String raw) {
        String trimmed = trimToNull(raw);
        if (trimmed == null)
            return null;
        if ("true".equalsIgnoreCase(trimmed) || "yes".equalsIgnoreCase(trimmed))
            return Boolean.TRUE;
        if ("false".equalsIgnoreCase(trimmed) || "no".equalsIgnoreCase(trimmed))
            return Boolean.FALSE;
        return null;
    }

    // Parses an optional or required request parameter into its matching Enum
    // constant
    private <E extends Enum<E>> E parseEnum(Class<E> enumClass, String raw, String fieldName, boolean required) {
        String trimmed = trimToNull(raw);
        if (trimmed == null) {
            if (required) {
                throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Missing required field: " + fieldName);
            }
            return null;
        }
        try {
            return Enum.valueOf(enumClass, trimmed.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid value for " + fieldName + ": " + trimmed);
        }
    }

    private void handleServiceException(HttpServletRequest req, HttpServletResponse resp, ServiceException e)
            throws IOException {
        if (e.getStatusCode() == HttpServletResponse.SC_UNAUTHORIZED) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        resp.sendError(e.getStatusCode(), e.getMessage());
    }
}