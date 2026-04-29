package com.uams.service;

import com.uams.exception.StorageException;
import com.uams.exception.ValidationException;
import com.uams.model.SessionContext;
import com.uams.model.Student;

import java.util.List;

/**
 * Service for managing student records.
 *
 * <p>All mutating operations require an {@link SessionContext} with the {@code ADMIN} role.
 * Read operations are accessible to any authenticated user.
 *
 * <p>Validation is performed before any storage interaction; a {@link ValidationException}
 * is thrown if required fields are missing or invalid.
 */
public interface StudentService {

    /**
     * Adds a new student to the system.
     *
     * <p>Required fields: {@code studentId}, {@code name}, {@code department}.
     * {@code year} and {@code semester} must each be ≥ 1.
     * The {@code studentId} must be unique.
     *
     * @param ctx     the session context of the caller; must have the {@code ADMIN} role
     * @param student the student to add
     * @throws ValidationException if any required field is null, empty, or invalid
     * @throws StorageException    if the record cannot be persisted
     */
    void addStudent(SessionContext ctx, Student student) throws ValidationException, StorageException;

    /**
     * Updates the fields of an existing student identified by {@code studentId}.
     *
     * @param ctx       the session context of the caller; must have the {@code ADMIN} role
     * @param studentId the unique identifier of the student to update
     * @param updates   a {@link Student} object carrying the new field values
     * @throws ValidationException if any updated field is null, empty, or invalid
     * @throws StorageException    if the student does not exist or the update fails
     */
    void updateStudent(SessionContext ctx, String studentId, Student updates)
            throws ValidationException, StorageException;

    /**
     * Deletes a student and cascades deletion of all their attendance records.
     *
     * @param ctx       the session context of the caller; must have the {@code ADMIN} role
     * @param studentId the unique identifier of the student to delete
     * @throws StorageException if the student does not exist or the deletion fails
     */
    void deleteStudent(SessionContext ctx, String studentId) throws StorageException;

    /**
     * Retrieves a student by their unique identifier.
     *
     * @param studentId the unique identifier to look up
     * @return the matching {@link Student}
     * @throws StorageException if no student with the given ID exists or the lookup fails
     */
    Student findById(String studentId) throws StorageException;

    /**
     * Searches for students whose {@code name} or {@code department} contains the given
     * query string (case-insensitive).
     *
     * @param nameOrDept the search term
     * @return a list of matching students; never {@code null}, may be empty
     * @throws StorageException if the search fails
     */
    List<Student> search(String nameOrDept) throws StorageException;
}
