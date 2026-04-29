package com.uams.model;

import com.uams.model.enums.Role;

/**
 * Immutable value object representing an authenticated user's session.
 * Passed through the CLI and service layers to enforce role-based access control.
 * No setters are provided — instances are created once at login and remain unchanged.
 */
public final class SessionContext {

    /** The ID of the authenticated user (studentId, facultyId, or adminId). */
    private final String userId;

    /** The role of the authenticated user. */
    private final Role role;

    /**
     * Constructs an immutable SessionContext.
     *
     * @param userId the linked entity ID of the authenticated user
     * @param role   the role of the authenticated user
     */
    public SessionContext(String userId, Role role) {
        this.userId = userId;
        this.role = role;
    }

    /** @return the authenticated user's linked entity ID */
    public String getUserId() {
        return userId;
    }

    /** @return the authenticated user's role */
    public Role getRole() {
        return role;
    }

    @Override
    public String toString() {
        return "SessionContext{" +
                "userId='" + userId + '\'' +
                ", role=" + role +
                '}';
    }
}
