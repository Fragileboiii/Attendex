package com.uams.service.impl;

import com.uams.exception.StorageException;
import com.uams.exception.ValidationException;
import com.uams.model.Course;
import com.uams.model.SessionContext;
import com.uams.model.enums.Role;
import com.uams.service.AuthService;
import com.uams.service.CourseService;
import com.uams.storage.StorageManager;

import java.util.List;

/**
 * Default implementation of {@link CourseService}.
 *
 * <p>All mutating operations enforce the {@code ADMIN} role via {@link AuthService#assertRole}.
 * Input validation is performed before any storage interaction.
 * Deleting a course cascades deletion of all associated attendance records.
 */
public class CourseServiceImpl implements CourseService {

    private final AuthService auth;
    private final StorageManager storage;

    /**
     * Constructs a {@code CourseServiceImpl} with the required dependencies.
     *
     * @param auth    the authentication service used for role enforcement
     * @param storage the storage manager used for persistence
     */
    public CourseServiceImpl(AuthService auth, StorageManager storage) {
        this.auth = auth;
        this.storage = storage;
    }

    /**
     * Adds a new course to the system.
     *
     * <p>Requires the {@code ADMIN} role. Validates that {@code courseId}, {@code courseName},
     * and {@code department} are non-null and non-blank, and that the {@code courseId}
     * is not already in use. {@code facultyId} is optional and may be {@code null}.
     *
     * @param ctx    the session context of the caller; must have the {@code ADMIN} role
     * @param course the course to add
     * @throws ValidationException if any required field is missing or the ID already exists
     * @throws StorageException    if the record cannot be persisted
     */
    @Override
    public void addCourse(SessionContext ctx, Course course)
            throws ValidationException, StorageException {
        auth.assertRole(ctx, Role.ADMIN);
        validateNonBlank(course.getCourseId(), "Course ID");
        validateNonBlank(course.getCourseName(), "Course Name");
        validateNonBlank(course.getDepartment(), "Department");

        if (storage.findCourse(course.getCourseId()).isPresent()) {
            throw new ValidationException("Course ID already exists: " + course.getCourseId());
        }

        storage.saveCourse(course);
    }

    /**
     * Updates the fields of an existing course identified by {@code courseId}.
     *
     * <p>Requires the {@code ADMIN} role. Validates that {@code courseName} and
     * {@code department} in the updates object are non-blank, and that the course exists.
     *
     * @param ctx      the session context of the caller; must have the {@code ADMIN} role
     * @param courseId the unique identifier of the course to update
     * @param updates  a {@link Course} object carrying the new field values
     * @throws ValidationException if any updated field is null, empty, or invalid
     * @throws StorageException    if the course does not exist or the update fails
     */
    @Override
    public void updateCourse(SessionContext ctx, String courseId, Course updates)
            throws ValidationException, StorageException {
        auth.assertRole(ctx, Role.ADMIN);
        validateNonBlank(updates.getCourseName(), "Course Name");
        validateNonBlank(updates.getDepartment(), "Department");

        if (storage.findCourse(courseId).isEmpty()) {
            throw new StorageException("Course not found: " + courseId);
        }

        updates.setCourseId(courseId);
        storage.updateCourse(updates);
    }

    /**
     * Deletes a course and cascades deletion of all associated attendance records.
     *
     * <p>Requires the {@code ADMIN} role. Throws if the course does not exist.
     *
     * @param ctx      the session context of the caller; must have the {@code ADMIN} role
     * @param courseId the unique identifier of the course to delete
     * @throws StorageException if the course does not exist or the deletion fails
     */
    @Override
    public void deleteCourse(SessionContext ctx, String courseId) throws StorageException {
        auth.assertRole(ctx, Role.ADMIN);

        if (storage.findCourse(courseId).isEmpty()) {
            throw new StorageException("Course not found: " + courseId);
        }

        storage.deleteAttendanceByCourse(courseId);
        storage.deleteCourse(courseId);
    }

    /**
     * Returns all courses belonging to the specified department.
     *
     * @param department the department name to filter by (exact match)
     * @return a list of matching courses; never {@code null}, may be empty
     * @throws StorageException if the query fails
     */
    @Override
    public List<Course> listByDepartment(String department) throws StorageException {
        return storage.findCoursesByDepartment(department);
    }

    /**
     * Assigns a faculty member to a course, replacing any previously assigned faculty.
     *
     * <p>Requires the {@code ADMIN} role. Verifies that both the course and the faculty
     * member exist before performing the assignment.
     *
     * @param ctx       the session context of the caller; must have the {@code ADMIN} role
     * @param courseId  the unique identifier of the course
     * @param facultyId the unique identifier of the faculty member to assign
     * @throws StorageException if the course or faculty member does not exist,
     *                          or the update fails
     */
    @Override
    public void assignFaculty(SessionContext ctx, String courseId, String facultyId)
            throws StorageException {
        auth.assertRole(ctx, Role.ADMIN);

        Course course = storage.findCourse(courseId)
                .orElseThrow(() -> new StorageException("Course not found: " + courseId));

        if (storage.findFaculty(facultyId).isEmpty()) {
            throw new StorageException("Faculty not found: " + facultyId);
        }

        course.setFacultyId(facultyId);
        storage.updateCourse(course);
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
