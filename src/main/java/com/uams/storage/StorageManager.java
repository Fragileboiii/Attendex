package com.uams.storage;

import com.uams.exception.StorageException;
import com.uams.model.AcademicCalendar;
import com.uams.model.AttendanceRecord;
import com.uams.model.Course;
import com.uams.model.Faculty;
import com.uams.model.Student;
import com.uams.model.UserCredential;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Abstraction over the persistence layer for the University Attendance Management System.
 *
 * <p>All mutating and querying operations declare {@link StorageException} so that
 * implementations can wrap any underlying I/O or JDBC error in a single typed exception
 * without leaking implementation details to callers.
 *
 * <p>Two implementations are provided:
 * <ul>
 *   <li>{@code JdbcStorageManager} — persists to MySQL via JDBC (primary backend)</li>
 *   <li>{@code CsvStorageManager}  — persists to CSV files (fallback when JDBC is unavailable)</li>
 * </ul>
 */
public interface StorageManager {

    // -------------------------------------------------------------------------
    // Students
    // -------------------------------------------------------------------------

    /**
     * Persists a new student record.
     *
     * @param s the student to save; must have a non-null, unique {@code studentId}
     * @throws StorageException if the record cannot be written or a duplicate ID exists
     */
    void saveStudent(Student s) throws StorageException;

    /**
     * Updates an existing student record identified by {@code s.getStudentId()}.
     *
     * @param s the student with updated field values
     * @throws StorageException if the record does not exist or cannot be updated
     */
    void updateStudent(Student s) throws StorageException;

    /**
     * Deletes the student with the given ID and cascades deletion of all associated
     * attendance records.
     *
     * @param studentId the unique identifier of the student to delete
     * @throws StorageException if the deletion fails
     */
    void deleteStudent(String studentId) throws StorageException;

    /**
     * Looks up a student by their unique identifier.
     *
     * @param studentId the unique identifier to search for
     * @return an {@link Optional} containing the student if found, or empty if not found
     * @throws StorageException if the lookup fails
     */
    Optional<Student> findStudent(String studentId) throws StorageException;

    /**
     * Returns all students whose {@code name} or {@code department} contains the given
     * query string (case-insensitive).
     *
     * @param query the search term to match against name and department
     * @return a list of matching students; never {@code null}, may be empty
     * @throws StorageException if the search fails
     */
    List<Student> findStudentsByNameOrDept(String query) throws StorageException;

    // -------------------------------------------------------------------------
    // Faculty
    // -------------------------------------------------------------------------

    /**
     * Persists a new faculty record.
     *
     * @param f the faculty member to save; must have a non-null, unique {@code facultyId}
     * @throws StorageException if the record cannot be written or a duplicate ID exists
     */
    void saveFaculty(Faculty f) throws StorageException;

    /**
     * Deletes the faculty member with the given ID. Courses previously assigned to this
     * faculty member should have their {@code facultyId} set to {@code null}.
     *
     * @param facultyId the unique identifier of the faculty member to delete
     * @throws StorageException if the deletion fails
     */
    void deleteFaculty(String facultyId) throws StorageException;

    /**
     * Looks up a faculty member by their unique identifier.
     *
     * @param facultyId the unique identifier to search for
     * @return an {@link Optional} containing the faculty member if found, or empty if not found
     * @throws StorageException if the lookup fails
     */
    Optional<Faculty> findFaculty(String facultyId) throws StorageException;

    // -------------------------------------------------------------------------
    // Courses
    // -------------------------------------------------------------------------

    /**
     * Persists a new course record.
     *
     * @param c the course to save; must have a non-null, unique {@code courseId}
     * @throws StorageException if the record cannot be written or a duplicate ID exists
     */
    void saveCourse(Course c) throws StorageException;

    /**
     * Updates an existing course record identified by {@code c.getCourseId()}.
     *
     * @param c the course with updated field values
     * @throws StorageException if the record does not exist or cannot be updated
     */
    void updateCourse(Course c) throws StorageException;

    /**
     * Deletes the course with the given ID and cascades deletion of all associated
     * attendance records.
     *
     * @param courseId the unique identifier of the course to delete
     * @throws StorageException if the deletion fails
     */
    void deleteCourse(String courseId) throws StorageException;

    /**
     * Looks up a course by its unique identifier.
     *
     * @param courseId the unique identifier to search for
     * @return an {@link Optional} containing the course if found, or empty if not found
     * @throws StorageException if the lookup fails
     */
    Optional<Course> findCourse(String courseId) throws StorageException;

    /**
     * Returns all courses belonging to the specified department.
     *
     * @param dept the department name to filter by (exact match)
     * @return a list of matching courses; never {@code null}, may be empty
     * @throws StorageException if the query fails
     */
    List<Course> findCoursesByDepartment(String dept) throws StorageException;

    // -------------------------------------------------------------------------
    // Attendance
    // -------------------------------------------------------------------------

    /**
     * Saves a new attendance record or updates an existing one with the same composite
     * key {@code (studentId, courseId, date)} — upsert semantics.
     *
     * @param r the attendance record to save or update
     * @throws StorageException if the operation fails
     */
    void saveOrUpdateAttendance(AttendanceRecord r) throws StorageException;

    /**
     * Returns all attendance records for the given course on the given date.
     *
     * @param courseId the course identifier
     * @param date     the class session date
     * @return a list of attendance records; never {@code null}, may be empty
     * @throws StorageException if the query fails
     */
    List<AttendanceRecord> findAttendance(String courseId, LocalDate date) throws StorageException;

    /**
     * Returns all attendance records associated with the given student across all courses.
     *
     * @param studentId the student identifier
     * @return a list of attendance records; never {@code null}, may be empty
     * @throws StorageException if the query fails
     */
    List<AttendanceRecord> findAttendanceByStudent(String studentId) throws StorageException;

    /**
     * Returns all attendance records associated with the given course across all dates.
     *
     * @param courseId the course identifier
     * @return a list of attendance records; never {@code null}, may be empty
     * @throws StorageException if the query fails
     */
    List<AttendanceRecord> findAttendanceByCourse(String courseId) throws StorageException;

    /**
     * Deletes all attendance records for the given student.
     * Called as part of the cascade when a student is deleted.
     *
     * @param studentId the student identifier whose records should be removed
     * @throws StorageException if the deletion fails
     */
    void deleteAttendanceByStudent(String studentId) throws StorageException;

    /**
     * Deletes all attendance records for the given course.
     * Called as part of the cascade when a course is deleted.
     *
     * @param courseId the course identifier whose records should be removed
     * @throws StorageException if the deletion fails
     */
    void deleteAttendanceByCourse(String courseId) throws StorageException;

    // -------------------------------------------------------------------------
    // Users (for authentication)
    // -------------------------------------------------------------------------

    /**
     * Persists a new user credential record.
     *
     * @param cred the credential to save; must have a non-null, unique {@code username}
     * @throws StorageException if the record cannot be written or a duplicate username exists
     */
    void saveCredential(UserCredential cred) throws StorageException;

    /**
     * Looks up the stored credential record for the given username.
     *
     * @param username the username to look up
     * @return an {@link Optional} containing the credential if found, or empty if not found
     * @throws StorageException if the lookup fails
     */
    Optional<UserCredential> findCredential(String username) throws StorageException;

    /**
     * Increments the {@code failedAttempts} counter for the given username by one.
     *
     * @param username the username whose counter should be incremented
     * @throws StorageException if the update fails
     */
    void incrementFailedAttempts(String username) throws StorageException;

    /**
     * Sets the {@code locked} flag to {@code true} for the given username.
     *
     * @param username the username of the account to lock
     * @throws StorageException if the update fails
     */
    void lockAccount(String username) throws StorageException;

    /**
     * Resets the {@code failedAttempts} counter to zero for the given username.
     * Called after a successful login.
     *
     * @param username the username whose counter should be reset
     * @throws StorageException if the update fails
     */
    void resetFailedAttempts(String username) throws StorageException;

    // -------------------------------------------------------------------------
    // Academic Calendar
    // -------------------------------------------------------------------------

    /**
     * Returns all academic calendar entries (one per course).
     *
     * @return list of calendar entries; never {@code null}, may be empty
     * @throws StorageException if the data cannot be retrieved
     */
    List<AcademicCalendar> findAllCalendarEntries() throws StorageException;

    /**
     * Looks up the academic calendar entry for a specific course.
     *
     * @param courseId the course identifier
     * @return an {@link Optional} containing the entry if found, or empty if not found
     * @throws StorageException if the lookup fails
     */
    Optional<AcademicCalendar> findCalendarEntry(String courseId) throws StorageException;

    /**
     * Saves or updates an academic calendar entry for a course.
     *
     * @param entry the calendar entry to save
     * @throws StorageException if the operation fails
     */
    void saveOrUpdateCalendarEntry(AcademicCalendar entry) throws StorageException;
}
