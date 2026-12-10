package com.group7.straytostay.filter;

import com.group7.straytostay.model.Role;
import com.group7.straytostay.model.User;
import com.group7.straytostay.util.SessionKeys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthFilterTest {

    private final HttpServletRequest req = mock(HttpServletRequest.class);
    private final HttpServletResponse resp = mock(HttpServletResponse.class);
    private final HttpSession session = mock(HttpSession.class);
    private final FilterChain chain = mock(FilterChain.class);
    private final AuthFilter filter = new AuthFilter() {
        @Override
        boolean ownsShelter(User user, long shelterId) {
            return shelterId == 1;
        }
    };

    @BeforeEach
    void setUp() {
        when(req.getContextPath()).thenReturn("");
        when(req.getMethod()).thenReturn("GET");
        when(req.getSession()).thenReturn(session);
        when(req.getSession(false)).thenReturn(session);
    }

    private void login(Role role) {
        when(session.getAttribute(SessionKeys.USER))
                .thenReturn(new User(1L, "u@example.com", null, "U", role, null, null, true));
    }

    private void open(String path) throws Exception {
        when(req.getServletPath()).thenReturn(path);
        filter.doFilter(req, resp, chain);
    }

    @Test
    void rolesPerPath() {
        assertEquals(Role.SHELTER_STAFF, AuthFilter.requiredRole("/shelter"));
        assertEquals(Role.SHELTER_STAFF, AuthFilter.requiredRole("/shelter/pet"));
        assertEquals(Role.ADOPTER, AuthFilter.requiredRole("/inquiries"));
        assertEquals(Role.ADOPTER, AuthFilter.requiredRole("/inquiries/apply"));
        assertEquals(Role.SHELTER_STAFF, AuthFilter.requiredRole("/shelter/inquiries"));
        assertNull(AuthFilter.requiredRole("/shelters"));
        assertNull(AuthFilter.requiredRole("/pets"));
        assertNull(AuthFilter.requiredRole("/login"));
    }

    @Test
    void publicPageNeedsNoLogin() throws Exception {
        open("/pets");
        verify(chain).doFilter(req, resp);
    }

    @Test
    void visitorIsSentToLoginAndThePageIsRemembered() throws Exception {
        when(req.getQueryString()).thenReturn("id=3");
        open("/shelter/pet");
        verify(session).setAttribute(SessionKeys.RETURN_TO, "/shelter/pet?id=3");
        verify(resp).sendRedirect("/login");
        verify(chain, never()).doFilter(any(), any());
    }

    @Test
    void postIsNotRemembered() throws Exception {
        when(req.getMethod()).thenReturn("POST");
        open("/inquiries/apply");
        verify(session, never()).setAttribute(anyString(), any());
        verify(resp).sendRedirect("/login");
    }

    @Test
    void wrongRoleIsForbidden() throws Exception {
        login(Role.ADOPTER);
        open("/shelter");
        verify(resp).sendError(403);
        verify(chain, never()).doFilter(any(), any());
    }

    @Test
    void staffAndAdminMayOpenTheDashboard() throws Exception {
        login(Role.SHELTER_STAFF);
        open("/shelter");
        login(Role.ADMIN);
        open("/shelter");
        verify(chain, times(2)).doFilter(req, resp);
    }

    @Test
    void anotherShelterIsForbidden() throws Exception {
        login(Role.SHELTER_STAFF);
        when(req.getParameter("shelterId")).thenReturn("2");
        open("/shelter/pet");
        verify(resp).sendError(403);
        when(req.getParameter("shelterId")).thenReturn("1");
        open("/shelter/pet");
        verify(chain).doFilter(req, resp);
    }

    @Test
    void canOpenChecksTheRoleOfThePage() {
        User staff = new User(1L, "s@example.com", null, "S", Role.SHELTER_STAFF, null, null, true);
        assertTrue(AuthFilter.canOpen(staff, "/shelter/pets/edit?id=3"));
        assertTrue(AuthFilter.canOpen(staff, "/pets?keyword=max"));
        assertFalse(AuthFilter.canOpen(staff, "/inquiries"));
        assertFalse(AuthFilter.canOpen(staff, "/inquiries/apply?petId=1"));
    }
}

