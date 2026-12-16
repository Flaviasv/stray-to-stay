package com.group7.straytostay.filter;

import com.group7.straytostay.model.Role;
import com.group7.straytostay.model.User;
import com.group7.straytostay.service.ShelterService;
import com.group7.straytostay.util.InputValidator;
import com.group7.straytostay.util.SessionKeys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Checks login, role and shelter ownership before a protected servlet runs.
 *   /shelter and below   shelter staff
 *   /inquiries and below adopters
 * Everything else is public. Not logged in: redirect to /login. Wrong role: 403.
 * Registered in web.xml, because the order of annotated filters is not defined.
 */
public class AuthFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        String path = path(req);
        Role required = requiredRole(path);
        if (required == null) {
            chain.doFilter(req, resp);
            return;
        }

        // Pages behind a login must not come back from the browser cache after logout.
        resp.setHeader("Cache-Control", "no-store");

        HttpSession session = req.getSession(false);
        User user = session == null ? null : (User) session.getAttribute(SessionKeys.USER);
        if (user == null) {
            if ("GET".equals(req.getMethod())) {
                req.getSession().setAttribute(SessionKeys.RETURN_TO, withQuery(path, req));
            }
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (user.getRole() != required && user.getRole() != Role.ADMIN) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String shelterId = req.getParameter("shelterId");
        if (required == Role.SHELTER_STAFF && shelterId != null
                && !ownsShelter(user, InputValidator.parseLong(shelterId, -1))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(req, resp);
    }

    /**
     * True when this user may open the page (a query string is allowed). Login uses it so a
     * remembered page from an earlier visit does not send the new user to a 403.
     */
    public static boolean canOpen(User user, String pathAndQuery) {
        int query = pathAndQuery.indexOf('?');
        Role required = requiredRole(query < 0 ? pathAndQuery : pathAndQuery.substring(0, query));
        return required == null || user.getRole() == required || user.getRole() == Role.ADMIN;
    }

    /** The role a path needs, or null when it is public. */
    static Role requiredRole(String path) {
        if (isUnder(path, "/shelter")) return Role.SHELTER_STAFF;
        if (isUnder(path, "/inquiries")) return Role.ADOPTER;
        return null;
    }

    /** Kept in its own method so tests can replace it. */
    boolean ownsShelter(User user, long shelterId) {
        return new ShelterService().isOwner(user, shelterId);
    }

    private static boolean isUnder(String path, String base) {
        return path.equals(base) || path.startsWith(base + "/");
    }

    /** Decoded by the container, so an encoded URL cannot skip the rules. */
    private static String path(HttpServletRequest req) {
        String info = req.getPathInfo();
        return info == null ? req.getServletPath() : req.getServletPath() + info;
    }

    private static String withQuery(String path, HttpServletRequest req) {
        return req.getQueryString() == null ? path : path + "?" + req.getQueryString();
    }
}
