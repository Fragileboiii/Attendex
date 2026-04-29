package com.uams.service.impl;

import com.uams.exception.StorageException;
import com.uams.exception.ValidationException;
import com.uams.model.SessionContext;
import com.uams.model.Student;
import com.uams.model.enums.Role;
import com.uams.service.AuthService;
import com.uams.service.StudentService;
import com.uams.storage.StorageManager;

import java.util.List;

/**
 * Default implementation of {@link StudentService}.
 *
 * <p>All mutating operations enforce the {@code ADMIN} role via {@link AuthService#assertRole}.
 * Input validation is performed before any storage interaction.
 */
public class StudentServiceImpl implements StudentService {

    private final AuthService auth;
    private final StorageManager storage;

    /**
     * Constructs a {@code StudentServiceImpl} with the required dependencies.
     *
     * @param auth    the authentication service used for role enforcement
     * @param storage the storage manager used for persistence
     */
    public StudentServiceImpl(AuthService auth, StorageManager storage) {
        this.auth = auth;
        this.storage = storage;
    }

    /**
     * Adds a new student to the system.
     *
     * <p>Requires the {@code ADMIN} role. Validates that {@code studentId}, {@code name},
     * and {@code department} are non-null and non-blank, and that the {@code studentId}
     * is not already in use.
     *
     * @param ctx     the session context of the caller; must have the {@code ADMIN} role
     * @param student the student to add
     * @throws ValidationException if any required field is missing or the ID already exists
     * @throws StorageException    if the record cannot be persisted
     */
    @Override
    public void addStudent(SessionContext ctx, Student student)
            throws ValidationException, StorageException {
        auth.assertRole(ctx, Role.ADMIN);
        validateNonBlank(student.getStudentId(), "Student ID");
        validateNonBlank(student.getName(), "Name");
        validateNonBlank(student.getDepartment(), "Department");

        if (storage.findStudent(student.getStudentId()).isPresent()) {
            throw new ValidationException("Student ID already exists: " + student.getStudentId());
        }

        storage.saveStudent(student);
    }

    /**
     * Updates the fields of an existing student identified by {@code studentId}.
     *
     * <p>Requires the {@code ADMIN} role. Validates that {@code name} and {@code department}
     * in the updates object are non-blank, and that the student exists.
     *
     * @param ctx       the session context of the caller; must have the {@code ADMIN} role
     * @param studentId the unique identifier of the student to update
     * @param updates   a {@link Student} object carrying the new field values
     * @throws ValidationException if any updated field is null, empty, or invalid
     * @throws StorageException    if the student does not exist or the update fails
     */
    @Override
    public void updateStudent(SessionContext ctx, String studentId, Student updates)
            throws ValidationException, StorageException {
        auth.assertRole(ctx, Role.ADMIN);
        validateNonBlank(updates.getName(), "Name");
        validateNonBlank(updates.getDepartment(), "Department");

        if (storage.findStudent(studentId).isEmpty()) {
            throw new StorageException("Student not found: " + studentId);
        }

        updates.setStudentId(studentId);
        storage.updateStudent(updates);
    }

    /**
     * Deletes a student and cascades deletion of all their attendance records.
     *
     * <p>Requires the {@code ADMIN} role. Throws if the student does not exist.
     *
     * @param ctx       the session context of the caller; must have the {@code ADMIN} role
     * @param studentId the unique identifier of the student to delete
     * @throws StorageException if the student does not exist or the deletion fails
     */
    @Override
    public void deleteStudent(SessionContext ctx, String studentId) throws StorageException {
        auth.assertRole(ctx, Role.ADMIN);

        if (storage.findStudent(studentId).isEmpty()) {
            throw new StorageException("Student not found: " + studentId);
        }

        storage.deleteAttendanceByStudent(studentId);
        storage.deleteStudent(studentId);
    }

    /**
     * Retrieves a student by their unique identifier.
     *
     * @param studentId the unique identifier to look up
     * @return the matching {@link Student}
     * @throws StorageException if no student with the given ID exists or the lookup fails
     */
    @Override
    public Student findById(String studentId) throws StorageException {
        return storage.findStudent(studentId)
                .orElseThrow(() -> new StorageException("Student not found: " + studentId));
    }

    /**
     * Searches for students whose {@code name} or {@code department} contains the given
     * query string (case-insensitive).
     *
     * @param nameOrDept the search term
     * @return a list of matching students; never {@code null}, may be empty
     * @throws StorageException if the search fails
     */
    @Override
    public List<Student> search(String nameOrDept) throws StorageException {
        return storage.findStudentsByNameOrDept(nameOrDept);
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
