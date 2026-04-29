package com.uams.service.impl;

import com.uams.exception.AuthException;
import com.uams.exception.StorageException;
import com.uams.model.SessionContext;
import com.uams.model.UserCredential;
import com.uams.model.enums.Role;
import com.uams.service.AuthService;
import com.uams.storage.StorageManager;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Optional;
import java.util.Set;

/**
 * Default implementation of {@link AuthService}.
 *
 * <p>Passwords are never stored in plain text — they are hashed with SHA-256 before
 * comparison. Active sessions are tracked in an identity-based {@link Set} so that
 * two {@link SessionContext} objects with identical field values are still treated as
 * distinct sessions.
 *
 * <p>Account lockout is enforced after 3 consecutive failed login attempts. Once locked,
 * an account can only be unlocked by an administrator directly in the storage layer.
 */
public class AuthServiceImpl implements AuthService {

    /** Underlying persistence layer used to look up and update credentials. */
    private final StorageManager storage;

    /**
     * Set of currently active sessions, keyed by object identity (not equality).
     * This ensures that two sessions with the same userId/role are treated as
     * independent sessions.
     */
    private final Set<SessionContext> activeSessions =
            Collections.newSetFromMap(new IdentityHashMap<>());

    /**
     * Constructs an {@code AuthServiceImpl} backed by the given {@link StorageManager}.
     *
     * @param storage the storage manager used to read and update user credentials
     */
    public AuthServiceImpl(StorageManager storage) {
        this.storage = storage;
    }

    /**
     * Hashes the given plain-text password using SHA-256 and returns the result as a
     * lowercase hex string.
     *
     * @param password the plain-text password to hash
     * @return the SHA-256 hex-encoded hash of the password
     * @throws RuntimeException if the SHA-256 algorithm is not available on this JVM
     */
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hashBytes.length * 2);
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>Implementation details:
     * <ol>
     *   <li>Looks up the credential by username; throws {@link AuthException} if not found.</li>
     *   <li>Throws {@link AuthException} if the account is already locked.</li>
     *   <li>Hashes the supplied password and compares it to the stored hash.</li>
     *   <li>On mismatch, increments the failed-attempts counter. If the updated count
     *       reaches 3, the account is locked before throwing.</li>
     *   <li>On match, resets the failed-attempts counter, creates a new
     *       {@link SessionContext}, registers it as active, and returns it.</li>
     * </ol>
     *
     * @param username the login username
     * @param password the plain-text password
     * @return an active {@link SessionContext} for the authenticated user
     * @throws AuthException if the username does not exist, the password is wrong,
     *                       or the account is locked
     */
    @Override
    public SessionContext login(String username, String password) throws AuthException {
        try {
            Optional<UserCredential> credOpt = storage.findCredential(username);
            if (credOpt.isEmpty()) {
                throw new AuthException("Invalid username or password.");
            }

            UserCredential cred = credOpt.get();

            if (cred.isLocked()) {
                throw new AuthException("Account locked. Contact administrator.");
            }

            String hashedPassword = hashPassword(password);
            if (!hashedPassword.equals(cred.getPasswordHash())) {
                storage.incrementFailedAttempts(username);

                // Re-read to get the updated failedAttempts value
                Optional<UserCredential> updatedCredOpt = storage.findCredential(username);
                int failedAttempts = updatedCredOpt.map(UserCredential::getFailedAttempts)
                        .orElse(0);

                if (failedAttempts >= 3) {
                    storage.lockAccount(username);
                    throw new AuthException("Account locked. Contact administrator.");
                }

                throw new AuthException("Invalid username or password.");
            }

            // Successful login — reset failed attempts and create session
            storage.resetFailedAttempts(username);
            SessionContext session = new SessionContext(cred.getLinkedId(), cred.getRole());
            activeSessions.add(session);
            return session;

        } catch (StorageException e) {
            throw new AuthException("Authentication failed due to a storage error.", e);
        }
    }

    /**
     * {@inheritDoc}
     *
     * <p>Removes the session from the active-sessions set. Subsequent calls to
     * {@link #assertRole} with this session will throw {@link AuthException}.
     *
     * @param session the session to invalidate; must not be {@code null}
     */
    @Override
    public void logout(SessionContext session) {
        activeSessions.remove(session);
    }

    /**
     * {@inheritDoc}
     *
     * <p>First verifies that the session is still active (i.e., has not been logged out).
     * Then checks that the session's role is one of the {@code permitted} roles.
     *
     * @param session   the session to validate
     * @param permitted one or more roles that are allowed to proceed
     * @throws AuthException if the session is not active or the role is not permitted
     */
    @Override
    public void assertRole(SessionContext session, Role... permitted) throws AuthException {
        if (!activeSessions.contains(session)) {
            throw new AuthException("Session is invalid or has expired.");
        }

        for (Role role : permitted) {
            if (session.getRole() == role) {
                return;
            }
        }

        throw new AuthException("Access denied. Required role: " + Arrays.toString(permitted));
    }
}
