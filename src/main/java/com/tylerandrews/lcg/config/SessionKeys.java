package com.tylerandrews.lcg.config;

// LAYER: back end | config | Defines names for user values stored in the session.
/** Names of the values stored in the HTTP session after a successful login. */
public final class SessionKeys {

    public static final String USER_ID = "userId";
    public static final String USERNAME = "username";
    public static final String ROLE = "role";

    private SessionKeys() {
    }
}