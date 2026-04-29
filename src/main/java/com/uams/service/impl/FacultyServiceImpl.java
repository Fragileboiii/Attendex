package com.uams.service.impl;

import com.uams.exception.StorageException;
import com.uams.exception.ValidationException;
import com.uams.model.Faculty;
import com.uams.model.SessionContext;
import com.uams.model.enums.Role;
import com.uams.service.AuthService;
import com.uams.service.FacultyService;
import com.uams.storage.StorageManager;

/**
 * Default implementation of {@link FacultyService}.
 *
 * <p>All mutating operations enforce the {@code ADMIN} role via {@link AuthService#assertRole}.
 * Input validation is performed before any storage interaction.
 * Removing a faculty member delegates to {@link StorageManager#deleteFaculty}, which is
 * responsible for unassigning the faculty member from any courses they were assigned to.
 */
public class FacultyServiceImpl implements FacultyService {

    private final AuthService auth;
    private final StorageManager storage;

    /**
     * Constructs a {@code FacultyServiceImpl} with the required dependencies.
     *
     * @param auth    the authentication service used for role enforcement
     * @param storage the storage manager used for persistence
     */
    public FacultyServiceImpl(AuthService auth, StorageManager storage) {
        this.auth = auth;
        this.storage = storage;
    }

    /**
     * Adds a new faculty member to the system.
     *
     * <p>Requires the {@code ADMIN} role. Validates that {@code facultyId}, {@code name},
     * and {@code department} are non-null and non-blank, and that the {@code facultyId}
     * is not already in use.
     *
     * @param ctx     the session context of the caller; must have the {@code ADMIN} role
     * @param faculty the faculty member to add
     * @throws ValidationException if any required field is missing or the ID already exists
     * @throws StorageException    if the record cannot be persisted
     */
    @Override
    public void addFaculty(SessionContext ctx, Faculty faculty)
            throws ValidationException, StorageException {
        auth.assertRole(ctx, Role.ADMIN);
        validateNonBlank(faculty.getFacultyId(), "Faculty ID");
        validateNonBlank(faculty.getName(), "Name");
        validateNonBlank(faculty.getDepartment(), "Department");

        if (storage.findFaculty(faculty.getFacultyId()).isPresent()) {
            throw new ValidationException("Faculty ID already exists: " + faculty.getFacultyId());
        }

        storage.saveFaculty(faculty);
    }

    /**
     * Removes a faculty member from the system and unassigns them from all courses.
     *
     * <p>Requires the {@code ADMIN} role. Throws if the faculty member does not exist.
     * The unassignment of courses is handled by the {@link StorageManager#deleteFaculty}
     * implementation.
     *
     * @param ctx       the session context of the caller; must have the {@code ADMIN} role
     * @param facultyId the unique identifier of the faculty member to remove
     * @throws StorageException if the faculty member does not exist or the deletion fails
     */
    @Override
    public void removeFaculty(SessionContext ctx, String facultyId) throws StorageException {
        auth.assertRole(ctx, Role.ADMIN);

        if (storage.findFaculty(facultyId).isEmpty()) {
            throw new StorageException("Faculty not found: " + facultyId);
        }

        storage.deleteFaculty(facultyId);
    }

    /**
     * Retrieves a faculty member by their unique identifier.
     *
     * @param facultyId the unique identifier to look up
     * @return the matching {@link Faculty}
     * @throws StorageException if no faculty member with the given ID exists or the lookup fails
     */
    @Override
    public Faculty findById(String facultyId) throws StorageException {
        return storage.findFaculty(facultyId)
                .orElseThrow(() -> new StorageException("Faculty not found: " + facultyId));
    }

    /**
     * Validates that the given value is non-null and non-blank.
     *
     * @param value     the value to check
     * @param fieldName the human-readable field name used in the exception message
     * @throws ValidationException if {@code value} is null or blank
     */
    private void validateNonBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " is required.");
        }
    }
}
