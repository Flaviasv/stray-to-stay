package com.group7.straytostay.util;

/** Names of the session attributes. JSPs can read USER and CSRF_TOKEN. */
public final class SessionKeys {

    public static final String USER = "user";
    public static final String CSRF_TOKEN = "csrfToken";
    /** Page to open after login. Set only by AuthFilter, never from a request parameter. */
    public static final String RETURN_TO = "returnTo";

    private SessionKeys() { }
}
