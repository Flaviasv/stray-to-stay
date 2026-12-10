package com.group7.straytostay.controller;

import com.group7.straytostay.filter.AuthFilter;
import com.group7.straytostay.filter.CsrfFilter;
import com.group7.straytostay.model.User;
import com.group7.straytostay.service.UserService;
import com.group7.straytostay.util.SessionKeys;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;
import java.util.Optional;

/**
 * GET  /login   the form
 * POST /login   email, password
 * POST /logout  ends the session
 *
 * Request attributes passed to auth/login.jsp:
 *   errors      Map&lt;String,String&gt;  key "form" when the login failed
 *   email       String              so the user does not type it again
 *   registered  Boolean             true right after a registration
 */
@WebServlet({"/login", "/logout"})
public class LoginServlet extends HttpServlet {

    private static final String VIEW = "/WEB-INF/views/auth/login.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/logout".equals(req.getServletPath())) {
            resp.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
            return;
        }
        User user = (User) req.getSession().getAttribute(SessionKeys.USER);
        if (user != null) {
            resp.sendRedirect(req.getContextPath() + homeFor(user));
            return;
        }
        req.setAttribute("registered", req.getParameter("registered") != null);
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/logout".equals(req.getServletPath())) {
            logout(req, resp);
            return;
        }
        String email = req.getParameter("email");
        Optional<User> user = users().authenticate(email, req.getParameter("password"));
        if (user.isEmpty()) {
            // One message for every reason, so it does not reveal which emails exist.
            req.setAttribute("errors", Map.of("form", "Wrong email or password."));
            req.setAttribute("email", email);
            req.getRequestDispatcher(VIEW).forward(req, resp);
            return;
        }
        resp.sendRedirect(req.getContextPath() + startSession(req, user.get()));
    }

    /** New session on login (prevents session fixation). Returns the path to open next. */
    private static String startSession(HttpServletRequest req, User user) {
        HttpSession old = req.getSession();
        String returnTo = (String) old.getAttribute(SessionKeys.RETURN_TO);
        old.invalidate();

        HttpSession session = req.getSession(true);
        session.setAttribute(SessionKeys.USER, user);
        CsrfFilter.newToken(session);
        // The remembered page may belong to someone else's role, e.g. /inquiries saved before a
        // shelter staff member logs in. Then the user's own home page is used instead.
        return returnTo != null && AuthFilter.canOpen(user, returnTo) ? returnTo : homeFor(user);
    }

    private static void logout(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        resp.sendRedirect(req.getContextPath() + "/");
    }

    private static String homeFor(User user) {
        return user.isShelterStaff() ? "/shelter/pets" : "/pets";
    }

    /** Kept in its own method so tests can replace it. */
    UserService users() {
        return new UserService();
    }
}
