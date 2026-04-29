package com.uams.service;

import com.uams.exception.StorageException;
import com.uams.exception.ValidationException;
import com.uams.model.Faculty;
import com.uams.model.SessionContext;

/**
 * Service for managing faculty records.
 *
 * <p>All mutating operations require an {@link SessionContext} with the {@code ADMIN} role.
 * Read operations are accessible to any authenticated user.
 *
 * <p>Removing a faculty member unassigns them from all courses they were assigned to
 * (sets {@code facultyId} to {@code null} on those courses).
 */
public interface FacultyService {

    /**
     * Adds a new faculty member to the system.
     *
     * <p>Required fields: {@code facultyId}, {@code name}, {@code department}.
     * The {@code facultyId} must be unique.
     *
     * @param ctx     the session context of the caller; must have the {@code ADMIN} role
     * @param faculty the faculty member to add
     * @throws ValidationException if any required field is null, empty, or invalid
     * @throws StorageException    if the record cannot be persisted
     */
    void addFaculty(SessionContext ctx, Faculty faculty) throws ValidationException, StorageException;

    /**
     * Removes a faculty member from the system and unassigns them from all courses.
     *
     * @param ctx       the session context of the caller; must have the {@code ADMIN} role
     * @param facultyId the unique identifier of the faculty member to remove
     * @throws StorageException if the faculty member does not exist or the deletion fails
     */
    void removeFaculty(SessionContext ctx, String facultyId) throws StorageException;

    /**
     * Retrieves a faculty member by their unique identifier.
     *
     * @param facultyId the unique identifier to look up
     * @return the matching {@link Faculty}
     * @throws StorageException if no faculty member with the given ID exists or the lookup fails
     */
    Faculty findById(String facultyId) throws StorageException;
}
