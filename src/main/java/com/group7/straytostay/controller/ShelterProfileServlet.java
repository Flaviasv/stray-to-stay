package com.group7.straytostay.controller;

import com.group7.straytostay.model.Role;
import com.group7.straytostay.model.Shelter;
import com.group7.straytostay.model.User;
import com.group7.straytostay.service.ServiceException;
import com.group7.straytostay.service.ShelterService;
import com.group7.straytostay.util.SessionKeys;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(urlPatterns = {"/shelter/profile"})
public class ShelterProfileServlet extends HttpServlet {

    private final ShelterService shelterService;

    public ShelterProfileServlet() {
        this(new ShelterService());
    }

    public ShelterProfileServlet(ShelterService shelterService) {
        this.shelterService = shelterService;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            User user = requireStaff(req);
            Shelter shelter = shelterService.findByOwner(user.getId())
                    .orElseThrow(() -> new ServiceException(
                            HttpServletResponse.SC_FORBIDDEN,
                            "No shelter profile is linked to your account."
                    ));
            req.setAttribute("shelter", shelter);
            req.getRequestDispatcher("/WEB-INF/views/shelter-profile.jsp").forward(req, resp);
        } catch (ServiceException e) {
            handleServiceException(req, resp, e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            User user = requireStaff(req);
            shelterService.updateProfile(
                    user.getId(),
                    req.getParameter("name"),
                    req.getParameter("description"),
                    req.getParameter("email"),
                    req.getParameter("phone"),
                    req.getParameter("addressLine"),
                    req.getParameter("postalCode"),
                    req.getParameter("city"),
                    req.getParameter("province"),
                    req.getParameter("website"),
                    req.getParameter("hours")
            );
            resp.sendRedirect(req.getContextPath() + "/shelter/profile?updated=true");
        } catch (ServiceException e) {
            handleServiceException(req, resp, e);
        }
    }

    private User requireStaff(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(SessionKeys.USER);
        if (user == null) {
            throw new ServiceException(HttpServletResponse.SC_UNAUTHORIZED, "Please log in to continue.");
        }
        if (user.getRole() != Role.SHELTER_STAFF) {
            throw new ServiceException(HttpServletResponse.SC_FORBIDDEN, "Access denied for role: " + user.getRole());
        }
        return user;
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