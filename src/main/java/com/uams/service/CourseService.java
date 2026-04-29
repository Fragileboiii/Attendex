package com.uams.service;

import com.uams.exception.StorageException;
import com.uams.exception.ValidationException;
import com.uams.model.Course;
import com.uams.model.SessionContext;

import java.util.List;

/**
 * Service for managing course records.
 *
 * <p>All mutating operations require an {@link SessionContext} with the {@code ADMIN} role.
 * Read operations are accessible to any authenticated user.
 *
 * <p>Deleting a course cascades deletion of all associated attendance records.
 */
public interface CourseService {

    /**
     * Adds a new course to the system.
     *
     * <p>Required fields: {@code courseId}, {@code courseName}, {@code department}.
     * {@code facultyId} is optional and may be {@code null}.
     * The {@code courseId} must be unique.
     *
     * @param ctx    the session context of the caller; must have the {@code ADMIN} role
     * @param course the course to add
     * @throws ValidationException if any required field is null, empty, or invalid
     * @throws StorageException    if the record cannot be persisted
     */
    void addCourse(SessionContext ctx, Course course) throws ValidationException, StorageException;

    /**
     * Updates the fields of an existing course identified by {@code courseId}.
     *
     * @param ctx      the session context of the caller; must have the {@code ADMIN} role
     * @param courseId the unique identifier of the course to update
     * @param updates  a {@link Course} object carrying the new field values
     * @throws ValidationException if any updated field is null, empty, or invalid
     * @throws StorageException    if the course does not exist or the update fails
     */
    void updateCourse(SessionContext ctx, String courseId, Course updates)
            throws ValidationException, StorageException;

    /**
     * Deletes a course and cascades deletion of all associated attendance records.
     *
     * @param ctx      the session context of the caller; must have the {@code ADMIN} role
     * @param courseId the unique identifier of the course to delete
     * @throws StorageException if the course does not exist or the deletion fails
     */
    void deleteCourse(SessionContext ctx, String courseId) throws StorageException;

    /**
     * Returns all courses belonging to the specified department.
     *
     * @param department the department name to filter by (exact match)
     * @return a list of matching courses; never {@code null}, may be empty
     * @throws StorageException if the query fails
     */
    List<Course> listByDepartment(String department) throws StorageException;

    /**
     * Assigns a faculty member to a course, replacing any previously assigned faculty.
     *
     * @param ctx       the session context of the caller; must have the {@code ADMIN} role
     * @param courseId  the unique identifier of the course
     * @param facultyId the unique identifier of the faculty member to assign
     * @throws StorageException if the course or faculty member does not exist,
     *                          or the update fails
     */
    void assignFaculty(SessionContext ctx, String courseId, String facultyId) throws StorageException;
}
