package com.group7.straytostay.controller;

import com.group7.straytostay.dao.DuplicateEmailException;
import com.group7.straytostay.model.Role;
import com.group7.straytostay.service.UserService;
import com.group7.straytostay.util.InputValidator;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * GET  /register  the form
 * POST /register  fullName, email, password, role, and shelterName and city for shelter staff
 *
 * Request attributes passed to auth/register.jsp after a failed POST:
 *   errors  Map&lt;String,String&gt;  field name to message
 *   fullName, email, role, shelterName, city  what the user typed (never the password)
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/auth/register.jsp";
    private static final List<String> REFILLED = List.of("fullName", "email", "role", "shelterName", "city");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String email = trim(req.getParameter("email"));
        String password = req.getParameter("password");
        String fullName = InputValidator.clean(req.getParameter("fullName"), 120);
        Role role = InputValidator.parseEnum(Role.class, req.getParameter("role"), null);
        String shelterName = InputValidator.clean(req.getParameter("shelterName"), 160);
        String city = InputValidator.clean(req.getParameter("city"), 80);

        Map<String, String> errors = validate(email, password, fullName, role, shelterName, city);
        if (errors.isEmpty()) {
            try {
                users().register(email, password, fullName, role, shelterName, city);
                resp.sendRedirect(req.getContextPath() + "/login?registered=1");
                return;
            } catch (DuplicateEmailException e) {
                errors.put("email", "This email is already registered.");
            }
        }
        req.setAttribute("errors", errors);
        for (String field : REFILLED) {
            req.setAttribute(field, req.getParameter(field));
        }
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    static Map<String, String> validate(String email, String password, String fullName, Role role,
                                        String shelterName, String city) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (fullName == null) {
            errors.put("fullName", "Enter your name (letters, digits and basic punctuation).");
        }
        if (!InputValidator.isValidEmail(email)) {
            errors.put("email", "Enter a valid email address.");
        }
        if (!InputValidator.isValidPassword(password)) {
            errors.put("password", "Use 8 to 72 characters with at least one letter and one digit.");
        }
        // ADMIN is never accepted from the form.
        if (role != Role.ADOPTER && role != Role.SHELTER_STAFF) {
            errors.put("role", "Choose adopter or shelter staff.");
        }
        if (role == Role.SHELTER_STAFF) {
            if (shelterName == null) {
                errors.put("shelterName", "Enter the name of your shelter.");
            }
            if (city == null) {
                errors.put("city", "Enter the city of your shelter.");
            }
        }
        return errors;
    }

    private static String trim(String s) {
        return s == null ? null : s.trim();
    }

    /** Kept in its own method so tests can replace it. */
    UserService users() {
        return new UserService();
    }
}
