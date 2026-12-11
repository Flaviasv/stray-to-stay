package com.group7.straytostay.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * Sends a page address that ends in a slash, such as /pets/, to the same address without it.
 * Servlets are mapped without the slash, so /pets/ would otherwise be a 404.
 * Runs first, before AuthFilter, and only for GET and HEAD.
 */
public class TrailingSlashFilter extends HttpFilter {

    @Override
    protected void doFilter(HttpServletRequest req, HttpServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        String method = req.getMethod();
        String target = ("GET".equals(method) || "HEAD".equals(method))
                ? withoutSlash(req.getContextPath(), req.getRequestURI())
                : null;
        if (target == null) {
            chain.doFilter(req, resp);
            return;
        }
        resp.sendRedirect(req.getQueryString() == null ? target : target + "?" + req.getQueryString());
    }

    /**
     * The address without its trailing slashes, or null when it should be left alone: the site
     * root, the static folder, which the container serves as a folder, and addresses containing
     * "//", which a browser could read as a link to another site.
     */
    static String withoutSlash(String contextPath, String uri) {
        String path = uri.substring(contextPath.length());
        if (!path.endsWith("/") || path.startsWith("/static/") || path.contains("//")) {
            return null;
        }
        String trimmed = path.substring(0, path.length() - 1);
        return trimmed.isEmpty() ? null : contextPath + trimmed;
    }
}
