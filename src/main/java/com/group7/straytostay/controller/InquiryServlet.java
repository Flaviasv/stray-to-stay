package com.group7.straytostay.controller;

import com.group7.straytostay.model.Inquiry;
import com.group7.straytostay.model.InquiryStatus;
import com.group7.straytostay.model.InquiryType;
import com.group7.straytostay.model.Role;
import com.group7.straytostay.service.InquiryService;
import com.group7.straytostay.service.ServiceException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

/**
 * Handles adoption and foster application endpoints for both adopters and shelter staff:
 * - GET  /inquiries                 : Lists applications (adopter's own applications, or shelter's incoming applications)
 * - POST /inquiries/apply           : Adopter submits a new inquiry for a pet
 * - POST /shelter/inquiries/status  : Shelter staff updates an inquiry status (NEW, READ, REPLIED, CLOSED)
 */
@WebServlet(urlPatterns = {
        "/inquiries",
        "/inquiries/apply",
        "/shelter/inquiries",
        "/shelter/inquiries/status"
})
public class InquiryServlet extends HttpServlet {

    private final InquiryService inquiryService = new InquiryService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            long userId = requireUserId(req);
            Role role = requireUserRole(req);
            String path = req.getServletPath();

            if ("/shelter/inquiries".equals(path)) {
                // Shelter staff dashboard view of incoming applications
                requireRole(role, Role.SHELTER_STAFF);

                String petIdParam = req.getParameter("petId");
                List<Inquiry> inquiries = (petIdParam != null && !petIdParam.isBlank())
                        ? inquiryService.getInquiriesForPet(parseRequiredLong(petIdParam, "petId"), userId)
                        : inquiryService.getInquiriesForShelterStaff(userId);

                req.setAttribute("inquiries", inquiries);
                req.getRequestDispatcher("/WEB-INF/views/shelter-inquiries.jsp").forward(req, resp);
            } else if ("/inquiries".equals(path)) {
                // Adopter view of their submitted applications
                requireRole(role, Role.ADOPTER);

                List<Inquiry> inquiries = inquiryService.getInquiriesForAdopter(userId);
                req.setAttribute("inquiries", inquiries);
                req.getRequestDispatcher("/WEB-INF/views/my-inquiries.jsp").forward(req, resp);
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (ServiceException e) {
            handleServiceException(req, resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            long userId = requireUserId(req);
            Role role = requireUserRole(req);
            String path = req.getServletPath();

            switch (path) {
                case "/inquiries/apply" -> handleApplyPost(req, resp, userId, role);
                case "/shelter/inquiries/status" -> handleStatusPost(req, resp, userId, role);
                default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (ServiceException e) {
            handleServiceException(req, resp, e);
        }
    }

    /**
     * Processes POST /inquiries/apply: submits an adoption/foster inquiry from an ADOPTER.
     */
    private void handleApplyPost(HttpServletRequest req, HttpServletResponse resp, long userId, Role role)
            throws IOException {
        requireRole(role, Role.ADOPTER);

        long petId = parseRequiredLong(req.getParameter("petId"), "petId");
        InquiryType inquiryType = parseEnum(InquiryType.class, req.getParameter("inquiryType"), "inquiryType");
        String message = req.getParameter("message");

        inquiryService.submitInquiry(petId, userId, inquiryType, message);

        // Post-Redirect-Get back to adopter's inquiries list
        resp.sendRedirect(req.getContextPath() + "/inquiries?submitted=true");
    }

    /**
     * Processes POST /shelter/inquiries/status: shelter staff updates an inquiry's status.
     */
    private void handleStatusPost(HttpServletRequest req, HttpServletResponse resp, long userId, Role role)
            throws IOException {
        requireRole(role, Role.SHELTER_STAFF);

        long inquiryId = parseRequiredLong(req.getParameter("id"), "id");
        InquiryStatus newStatus = parseEnum(InquiryStatus.class, req.getParameter("status"), "status");

        inquiryService.updateInquiryStatus(inquiryId, newStatus, userId);

        // Post-Redirect-Get back to shelter inquiries dashboard
        resp.sendRedirect(req.getContextPath() + "/shelter/inquiries?statusUpdated=true");
    }

    // --- Session, Authorization & Parsing Helpers ---

    private long requireUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            throw new ServiceException(HttpServletResponse.SC_UNAUTHORIZED, "Please log in to continue.");
        }
        return ((Number) session.getAttribute("userId")).longValue();
    }

    private Role requireUserRole(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        Object roleAttr = session != null ? session.getAttribute("role") : null;
        if (roleAttr == null) {
            throw new ServiceException(HttpServletResponse.SC_FORBIDDEN, "User role is missing from session.");
        }
        try {
            return Role.valueOf(roleAttr.toString().trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ServiceException(HttpServletResponse.SC_FORBIDDEN, "Invalid user role.");
        }
    }

    private void requireRole(Role actual, Role expected) {
        if (actual != expected) {
            throw new ServiceException(HttpServletResponse.SC_FORBIDDEN, "Access denied for role: " + actual);
        }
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

    private <E extends Enum<E>> E parseEnum(Class<E> enumClass, String raw, String fieldName) {
        if (raw == null || raw.isBlank()) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Missing required field: " + fieldName);
        }
        try {
            return Enum.valueOf(enumClass, raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ServiceException(HttpServletResponse.SC_BAD_REQUEST, "Invalid value for " + fieldName + ": " + raw);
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
