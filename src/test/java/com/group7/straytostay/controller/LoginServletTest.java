package com.group7.straytostay.controller;

import com.group7.straytostay.model.Role;
import com.group7.straytostay.model.User;
import com.group7.straytostay.service.UserService;
import com.group7.straytostay.util.SessionKeys;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LoginServletTest {

    private final HttpServletRequest req = mock(HttpServletRequest.class);
    private final HttpServletResponse resp = mock(HttpServletResponse.class);
    private final HttpSession oldSession = mock(HttpSession.class);
    private final HttpSession newSession = mock(HttpSession.class);
    private final RequestDispatcher view = mock(RequestDispatcher.class);
    private final UserService service = mock(UserService.class);
    private final LoginServlet servlet = new LoginServlet() {
        @Override
        UserService users() {
            return service;
        }
    };

    @BeforeEach
    void setUp() {
        when(req.getContextPath()).thenReturn("");
        when(req.getServletPath()).thenReturn("/login");
        when(req.getParameter("email")).thenReturn("u@example.com");
        when(req.getParameter("password")).thenReturn("Password1");
        when(req.getSession()).thenReturn(oldSession);
        when(req.getSession(true)).thenReturn(newSession);
        when(req.getSession(false)).thenReturn(oldSession);
        when(req.getRequestDispatcher(anyString())).thenReturn(view);
        when(service.authenticate(any(), any())).thenReturn(Optional.empty());
    }

    private User accept(Role role) {
        User user = new User(1L, "u@example.com", null, "U", role, null, null, true);
        when(service.authenticate("u@example.com", "Password1")).thenReturn(Optional.of(user));
        return user;
    }

    @Test
    void loginReplacesTheSession() throws Exception {
        User user = accept(Role.ADOPTER);
        servlet.doPost(req, resp);
        verify(oldSession).invalidate();
        verify(newSession).setAttribute(SessionKeys.USER, user);
        verify(resp).sendRedirect("/pets");
    }

    @Test
    void staffGoToTheDashboard() throws Exception {
        accept(Role.SHELTER_STAFF);
        servlet.doPost(req, resp);
        verify(resp).sendRedirect("/shelter/pets");
    }

    @Test
    void rememberedPageOpensAfterLogin() throws Exception {
        accept(Role.SHELTER_STAFF);
        when(oldSession.getAttribute(SessionKeys.RETURN_TO)).thenReturn("/shelter/pet?id=3");
        servlet.doPost(req, resp);
        verify(resp).sendRedirect("/shelter/pet?id=3");
    }

    @Test
    void rememberedPageForAnotherRoleIsSkipped() throws Exception {
        accept(Role.SHELTER_STAFF);
        when(oldSession.getAttribute(SessionKeys.RETURN_TO)).thenReturn("/inquiries");
        servlet.doPost(req, resp);
        verify(resp).sendRedirect("/shelter/pets");
    }

    @Test
    void failedLoginShowsTheFormAgain() throws Exception {
        servlet.doPost(req, resp);
        verify(req).setAttribute("errors", Map.of("form", "Wrong email or password."));
        verify(view).forward(req, resp);
        verify(oldSession, never()).invalidate();
    }

    @Test
    void logoutEndsTheSession() throws Exception {
        when(req.getServletPath()).thenReturn("/logout");
        servlet.doPost(req, resp);
        verify(oldSession).invalidate();
        verify(resp).sendRedirect("/");
    }

    @Test
    void logoutByGetIsNotAllowed() throws Exception {
        when(req.getServletPath()).thenReturn("/logout");
        servlet.doGet(req, resp);
        verify(resp).sendError(405);
        verify(oldSession, never()).invalidate();
    }
}
