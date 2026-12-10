package com.group7.straytostay.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TrailingSlashFilterTest {

    private final HttpServletRequest req = mock(HttpServletRequest.class);
    private final HttpServletResponse resp = mock(HttpServletResponse.class);
    private final FilterChain chain = mock(FilterChain.class);
    private final TrailingSlashFilter filter = new TrailingSlashFilter();

    @Test
    void slashIsRemovedFromPages() {
        assertEquals("/pets", TrailingSlashFilter.withoutSlash("", "/pets/"));
        assertEquals("/app/shelter/pets", TrailingSlashFilter.withoutSlash("/app", "/app/shelter/pets/"));
    }

    @Test
    void otherAddressesAreLeftAlone() {
        assertNull(TrailingSlashFilter.withoutSlash("", "/pets"));
        assertNull(TrailingSlashFilter.withoutSlash("", "/"));
        assertNull(TrailingSlashFilter.withoutSlash("/app", "/app/"));
        assertNull(TrailingSlashFilter.withoutSlash("", "/static/css/"));
        assertNull(TrailingSlashFilter.withoutSlash("", "//evil.example/"));
    }

    @Test
    void getIsRedirectedWithItsQuery() throws Exception {
        when(req.getMethod()).thenReturn("GET");
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestURI()).thenReturn("/pets/");
        when(req.getQueryString()).thenReturn("keyword=max");
        filter.doFilter(req, resp, chain);
        verify(resp).sendRedirect("/pets?keyword=max");
        verify(chain, never()).doFilter(req, resp);
    }

    @Test
    void postIsNotRedirected() throws Exception {
        when(req.getMethod()).thenReturn("POST");
        when(req.getContextPath()).thenReturn("");
        when(req.getRequestURI()).thenReturn("/login/");
        filter.doFilter(req, resp, chain);
        verify(resp, never()).sendRedirect(anyString());
        verify(chain).doFilter(req, resp);
    }
}
