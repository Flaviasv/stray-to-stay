package com.group7.straytostay.filter;

import com.group7.straytostay.util.SessionKeys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CsrfFilterTest {

    private final HttpServletRequest req = mock(HttpServletRequest.class);
    private final HttpServletResponse resp = mock(HttpServletResponse.class);
    private final HttpSession session = mock(HttpSession.class);
    private final FilterChain chain = mock(FilterChain.class);
    private final CsrfFilter filter = new CsrfFilter();

    @BeforeEach
    void setUp() {
        when(req.getServletPath()).thenReturn("/login");
        when(req.getSession()).thenReturn(session);
        when(req.getSession(false)).thenReturn(session);
    }

    private void send(String method, String token) throws Exception {
        when(req.getMethod()).thenReturn(method);
        when(req.getParameter("csrfToken")).thenReturn(token);
        filter.doFilter(req, resp, chain);
    }

    @Test
    void getCreatesATokenOnce() throws Exception {
        send("GET", null);
        verify(session).setAttribute(eq(SessionKeys.CSRF_TOKEN), anyString());
        when(session.getAttribute(SessionKeys.CSRF_TOKEN)).thenReturn("abc");
        send("GET", null);
        verify(session, times(1)).setAttribute(anyString(), any());
        verify(chain, times(2)).doFilter(req, resp);
    }

    @Test
    void staticFilesDoNotStartASession() throws Exception {
        when(req.getServletPath()).thenReturn("/static/css/main.css");
        send("GET", null);
        verify(req, never()).getSession();
        verify(chain).doFilter(req, resp);
    }

    @Test
    void postWithTheRightTokenPasses() throws Exception {
        when(session.getAttribute(SessionKeys.CSRF_TOKEN)).thenReturn("abc");
        send("POST", "abc");
        verify(chain).doFilter(req, resp);
    }

    @Test
    void postWithWrongOrMissingTokenIsForbidden() throws Exception {
        when(session.getAttribute(SessionKeys.CSRF_TOKEN)).thenReturn("abc");
        send("POST", "abd");
        send("POST", null);
        verify(resp, times(2)).sendError(403);
        verify(chain, never()).doFilter(any(), any());
    }

    @Test
    void postWithoutASessionIsForbidden() throws Exception {
        when(req.getSession(false)).thenReturn(null);
        send("POST", "abc");
        verify(resp).sendError(403);
    }

    @Test
    void tokensAreLongAndDifferent() {
        String first = CsrfFilter.newToken(session);
        assertEquals(43, first.length());
        assertNotEquals(first, CsrfFilter.newToken(session));
    }

    @Test
    void onlyPagesGetASession() {
        assertTrue(CsrfFilter.isPage("/pets"));
        assertTrue(CsrfFilter.isPage("/login"));
        assertFalse(CsrfFilter.isPage("/photos"));
        assertFalse(CsrfFilter.isPage("/static/css/main.css"));
        assertFalse(CsrfFilter.isPage("/health"));
    }
}
