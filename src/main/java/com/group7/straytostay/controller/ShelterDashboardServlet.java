package com.group7.straytostay.controller;

import com.group7.straytostay.model.Shelter;
import com.group7.straytostay.model.User;
import com.group7.straytostay.service.PetService;
import com.group7.straytostay.service.ShelterService;
import com.group7.straytostay.util.SessionKeys;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Optional;

/**
 * GET /shelter/pets  the shelter dashboard: all of the shelter's pets, whatever their status.
 * GET /shelter       redirects to /shelter/pets.
 * AuthFilter lets only shelter staff reach these paths.
 *
 * Request attributes passed to shelter-pets.jsp:
 *   shelter  Shelter    the staff member's shelter
 *   pets     List&lt;Pet&gt;  newest first
 *   message  String     confirmation after a save, or null
 */
@WebServlet({"/shelter", "/shelter/pets"})
public class ShelterDashboardServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/shelter-pets.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/shelter".equals(req.getServletPath())) {
            resp.sendRedirect(req.getContextPath() + "/shelter/pets");
            return;
        }
        User user = (User) req.getSession().getAttribute(SessionKeys.USER);
        Optional<Shelter> shelter = new ShelterService().findByOwner(user.getId());
        if (shelter.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        req.setAttribute("shelter", shelter.get());
        req.setAttribute("pets", new PetService().getPetsForShelter(shelter.get().getId()));
        req.setAttribute("message", messageFor(req));
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    /** The listing forms redirect here with one of these flags after a successful save. */
    static String messageFor(HttpServletRequest req) {
        if (req.getParameter("created") != null) return "Animal added.";
        if (req.getParameter("updated") != null) return "Changes saved.";
        if (req.getParameter("statusUpdated") != null) return "Status updated.";
        return null;
    }
}
