package com.uams.model;

import com.uams.model.enums.Role;

/**
 * Represents the authentication credentials and account state for a system user.
 */
public class UserCredential {

    /** Unique username used to log in. */
    private String username;

    /** SHA-256 hash of the user's password. */
    private String passwordHash;

    /** Role assigned to this user (ADMIN, FACULTY, or STUDENT). */
    private Role role;

    /** The ID of the linked entity (studentId, facultyId, or adminId). */
    private String linkedId;

    /** Number of consecutive failed login attempts since the last successful login. */
    private int failedAttempts;

    /** Whether the account is locked due to too many failed attempts. */
    private boolean locked;

    /**
     * Constructs a UserCredential with all fields.
     *
     * @param username       unique login username
     * @param passwordHash   SHA-256 hash of the password
     * @param role           role assigned to this user
     * @param linkedId       ID of the linked entity (student/faculty/admin)
     * @param failedAttempts number of consecutive failed login attempts
     * @param locked         whether the account is currently locked
     */
    public UserCredential(String username, String passwordHash, Role role,
                          String linkedId, int failedAttempts, boolean locked) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.linkedId = linkedId;
        this.failedAttempts = failedAttempts;
        this.locked = locked;
    }

    /** @return the username */
    public String getUsername() {
        return username;
    }

    /** @param username the username */
    public void setUsername(String username) {
        this.username = username;
    }

    /** @return the SHA-256 password hash */
    public String getPasswordHash() {
        return passwordHash;
    }

    /** @param passwordHash the SHA-256 password hash */
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /** @return the user's role */
    public Role getRole() {
        return role;
    }

    /** @param role the user's role */
    public void setRole(Role role) {
        this.role = role;
    }

    /** @return the linked entity ID */
    public String getLinkedId() {
        return linkedId;
    }

    /** @param linkedId the linked entity ID */
    public void setLinkedId(String linkedId) {
        this.linkedId = linkedId;
    }

    /** @return the number of consecutive failed login attempts */
    public int getFailedAttempts() {
        return failedAttempts;
    }

    /** @param failedAttempts the number of consecutive failed login attempts */
    public void setFailedAttempts(int failedAttempts) {
        this.failedAttempts = failedAttempts;
    }

    /** @return {@code true} if the account is locked */
    public boolean isLocked() {
        return locked;
    }

    /** @param locked {@code true} to lock the account */
    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    @Override
    public String toString() {
        return "UserCredential{" +
                "username='" + username + '\'' +
                ", role=" + role +
                ", linkedId='" + linkedId + '\'' +
                ", failedAttempts=" + failedAttempts +
                ", locked=" + locked +
                '}';
    }
}
