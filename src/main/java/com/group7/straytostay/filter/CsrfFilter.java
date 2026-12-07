package com.group7.straytostay.filter;

import com.group7.straytostay.util.SessionKeys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;

/**
 * One token per session, checked on every request that can change data. Forms send it as
 *   &lt;input type="hidden" name="csrfToken" value="${csrfToken}"&gt;
 */
public class CsrfFilter extends HttpFilter {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        if (SAFE_METHODS.contains(req.getMethod())) {
            if (isPage(req.getServletPath())) {
                HttpSession session = req.getSession();
                if (session.getAttribute(SessionKeys.CSRF_TOKEN) == null) {
                    newToken(session);
                }
            }
            chain.doFilter(req, resp);
            return;
        }

        HttpSession session = req.getSession(false);
        String expected = session == null ? null : (String) session.getAttribute(SessionKeys.CSRF_TOKEN);
        if (!same(expected, req.getParameter(SessionKeys.CSRF_TOKEN))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        chain.doFilter(req, resp);
    }

    public static String newToken(HttpSession session) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        session.setAttribute(SessionKeys.CSRF_TOKEN, token);
        return token;
    }

    /**
     * Stylesheets, images, pet photos and the health check do not need a session.
     * For /photos/* the container puts "/photos" in the servlet path and the file name in the path info.
     */
    static boolean isPage(String path) {
        return !path.startsWith("/static/") && !path.equals("/photos") && !path.equals("/health");
    }

    private static boolean same(String expected, String sent) {
        return expected != null && sent != null && MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), sent.getBytes(StandardCharsets.UTF_8));
    }
}
