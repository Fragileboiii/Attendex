package com.uams.service;

import com.uams.exception.AuthException;
import com.uams.model.SessionContext;
import com.uams.model.enums.Role;

/**
 * Service responsible for authentication and session management.
 *
 * <p>Tracks failed login attempts per username and locks accounts after 3 consecutive
 * failures. Role enforcement is delegated to {@link #assertRole} so that every service
 * method requiring a specific role can call it as a guard.
 */
public interface AuthService {

    /**
     * Authenticates a user with the given credentials and returns an active session.
     *
     * <p>On success the failed-attempts counter for the username is reset to zero.
     * On failure the counter is incremented; if it reaches 3 the account is locked
     * and subsequent calls throw {@link AuthException} regardless of the password.
     *
     * @param username the login username
     * @param password the plain-text password (will be hashed and compared)
     * @return a {@link SessionContext} containing the user's role and linked entity ID
     * @throws AuthException if the credentials are invalid, the account is locked,
     *                       or the username does not exist
     */
    SessionContext login(String username, String password) throws AuthException;

    /**
     * Invalidates the given session so that subsequent {@link #assertRole} calls on it
     * throw {@link AuthException}.
     *
     * @param session the session to invalidate; must not be {@code null}
     */
    void logout(SessionContext session);

    /**
     * Verifies that the session's role is one of the permitted roles.
     *
     * <p>Also verifies that the session has not been invalidated via {@link #logout}.
     *
     * @param session   the active session to check
     * @param permitted one or more roles that are allowed to proceed
     * @throws AuthException if the session is invalid or the session's role is not
     *                       in the {@code permitted} set
     */
    void assertRole(SessionContext session, Role... permitted) throws AuthException;
}
