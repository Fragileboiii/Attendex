package com.uams.storage.memory;

import com.uams.exception.StorageException;
import com.uams.model.AttendanceRecord;
import com.uams.model.Course;
import com.uams.model.Faculty;
import com.uams.model.Student;
import com.uams.model.UserCredential;
import com.uams.storage.StorageManager;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * In-memory implementation of {@link StorageManager} backed by {@link HashMap}s and
 * an {@link ArrayList}.
 *
 * <p>This implementation is intended exclusively for unit and property-based tests so
 * that tests can run without any filesystem or database dependencies. All data is held
 * in the JVM heap and is discarded when the instance is garbage-collected.
 *
 * <p>Thread-safety is <em>not</em> guaranteed; this class is designed for single-threaded
 * test scenarios only.
 */
public class InMemoryStorageManager implements StorageManager {

    /** Students keyed by studentId. */
    private final Map<String, Student> students = new HashMap<>();

    /** Faculty members keyed by facultyId. */
    private final Map<String, Faculty> faculty = new HashMap<>();

    /** Courses keyed by courseId. */
    private final Map<String, Course> courses = new HashMap<>();

    /** User credentials keyed by username. */
    private final Map<String, UserCredential> credentials = new HashMap<>();

    /** All attendance records stored as a flat list; upsert semantics are applied on write. */
    private final List<AttendanceRecord> attendanceRecords = new ArrayList<>();

    // -------------------------------------------------------------------------
    // Students
    // -------------------------------------------------------------------------

    /** {@inheritDoc} */
    @Override
    public void saveStudent(Student s) throws StorageException {
        students.put(s.getStudentId(), s);
    }

    /** {@inheritDoc} */
    @Override
    public void updateStudent(Student s) throws StorageException {
        students.put(s.getStudentId(), s);
    }

    /**
     * Deletes the student with the given ID and cascades deletion of all associated
     * attendance records.
     *
     * {@inheritDoc}
     */
    @Override
    public void deleteStudent(String studentId) throws StorageException {
        students.remove(studentId);
        deleteAttendanceByStudent(studentId);
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Student> findStudent(String studentId) throws StorageException {
        return Optional.ofNullable(students.get(studentId));
    }

    /**
     * Returns all students whose {@code name} or {@code department} contains the given
     * query string (case-insensitive).
     *
     * {@inheritDoc}
     */
    @Override
    public List<Student> findStudentsByNameOrDept(String query) throws StorageException {
        if (query == null) {
            return Collections.emptyList();
        }
        String lower = query.toLowerCase();
        return students.values().stream()
                .filter(s -> (s.getName() != null && s.getName().toLowerCase().contains(lower))
                        || (s.getDepartment() != null && s.getDepartment().toLowerCase().contains(lower)))
                .collect(Collectors.toList());
    }

    /**
     * Convenience method for tests: returns all students currently in storage.
     *
     * @return an unmodifiable view of all stored students
     */
    public List<Student> findAllStudents() {
        return new ArrayList<>(students.values());
    }

    // -------------------------------------------------------------------------
    // Faculty
    // -------------------------------------------------------------------------

    /** {@inheritDoc} */
    @Override
    public void saveFaculty(Faculty f) throws StorageException {
        faculty.put(f.getFacultyId(), f);
    }

    /**
     * Deletes the faculty member with the given ID and sets {@code facultyId} to
     * {@code null} on any course that was assigned to this faculty member.
     *
     * {@inheritDoc}
     */
    @Override
    public void deleteFaculty(String facultyId) throws StorageException {
        faculty.remove(facultyId);
        // Unassign from any courses that reference this faculty member
        for (Course c : courses.values()) {
            if (facultyId.equals(c.getFacultyId())) {
                c.setFacultyId(null);
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Faculty> findFaculty(String facultyId) throws StorageException {
        return Optional.ofNullable(faculty.get(facultyId));
    }

    // -------------------------------------------------------------------------
    // Courses
    // -------------------------------------------------------------------------

    /** {@inheritDoc} */
    @Override
    public void saveCourse(Course c) throws StorageException {
        courses.put(c.getCourseId(), c);
    }

    /** {@inheritDoc} */
    @Override
    public void updateCourse(Course c) throws StorageException {
        courses.put(c.getCourseId(), c);
    }

    /**
     * Deletes the course with the given ID and cascades deletion of all associated
     * attendance records.
     *
     * {@inheritDoc}
     */
    @Override
    public void deleteCourse(String courseId) throws StorageException {
        courses.remove(courseId);
        deleteAttendanceByCourse(courseId);
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Course> findCourse(String courseId) throws StorageException {
        return Optional.ofNullable(courses.get(courseId));
    }

    /**
     * Returns all courses whose {@code department} exactly matches the given string.
     *
     * {@inheritDoc}
     */
    @Override
    public List<Course> findCoursesByDepartment(String dept) throws StorageException {
        if (dept == null) {
            return Collections.emptyList();
        }
        return courses.values().stream()
                .filter(c -> dept.equals(c.getDepartment()))
                .collect(Collectors.toList());
    }

    /**
     * Convenience method for tests: returns all courses currently in storage.
     *
     * @return a new list containing all stored courses
     */
    public List<Course> findAllCourses() {
        return new ArrayList<>(courses.values());
    }

    // -------------------------------------------------------------------------
    // Attendance
    // -------------------------------------------------------------------------

    /**
     * Saves or updates an attendance record using upsert semantics on the composite key
     * {@code (studentId, courseId, date)}.  If a record with the same triple already
     * exists it is replaced; otherwise the new record is appended.
     *
     * {@inheritDoc}
     */
    @Override
    public void saveOrUpdateAttendance(AttendanceRecord r) throws StorageException {
        for (int i = 0; i < attendanceRecords.size(); i++) {
            AttendanceRecord existing = attendanceRecords.get(i);
            if (existing.getStudentId().equals(r.getStudentId())
                    && existing.getCourseId().equals(r.getCourseId())
                    && existing.getDate().equals(r.getDate())) {
                attendanceRecords.set(i, r);
                return;
            }
        }
        attendanceRecords.add(r);
    }

    /**
     * Returns all attendance records for the given course on the given date.
     *
     * {@inheritDoc}
     */
    @Override
    public List<AttendanceRecord> findAttendance(String courseId, LocalDate date) throws StorageException {
        return attendanceRecords.stream()
                .filter(r -> r.getCourseId().equals(courseId) && r.getDate().equals(date))
                .collect(Collectors.toList());
    }

    /**
     * Returns all attendance records associated with the given student across all courses.
     *
     * {@inheritDoc}
     */
    @Override
    public List<AttendanceRecord> findAttendanceByStudent(String studentId) throws StorageException {
        return attendanceRecords.stream()
                .filter(r -> r.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }

    /**
     * Returns all attendance records associated with the given course across all dates.
     *
     * {@inheritDoc}
     */
    @Override
    public List<AttendanceRecord> findAttendanceByCourse(String courseId) throws StorageException {
        return attendanceRecords.stream()
                .filter(r -> r.getCourseId().equals(courseId))
                .collect(Collectors.toList());
    }

    /**
     * Removes all attendance records whose {@code studentId} matches the given value.
     *
     * {@inheritDoc}
     */
    @Override
    public void deleteAttendanceByStudent(String studentId) throws StorageException {
        attendanceRecords.removeIf(r -> r.getStudentId().equals(studentId));
    }

    /**
     * Removes all attendance records whose {@code courseId} matches the given value.
     *
     * {@inheritDoc}
     */
    @Override
    public void deleteAttendanceByCourse(String courseId) throws StorageException {
        attendanceRecords.removeIf(r -> r.getCourseId().equals(courseId));
    }

    // -------------------------------------------------------------------------
    // Users (for authentication)
    // -------------------------------------------------------------------------

    /** {@inheritDoc} */
    @Override
    public Optional<UserCredential> findCredential(String username) throws StorageException {
        return Optional.ofNullable(credentials.get(username));
    }

    /**
     * Increments the {@code failedAttempts} counter for the given username by one.
     * If the username is not found this method is a no-op.
     *
     * {@inheritDoc}
     */
    @Override
    public void incrementFailedAttempts(String username) throws StorageException {
        UserCredential cred = credentials.get(username);
        if (cred != null) {
            cred.setFailedAttempts(cred.getFailedAttempts() + 1);
        }
    }

    /**
     * Sets the {@code locked} flag to {@code true} for the given username.
     * If the username is not found this method is a no-op.
     *
     * {@inheritDoc}
     */
    @Override
    public void lockAccount(String username) throws StorageException {
        UserCredential cred = credentials.get(username);
        if (cred != null) {
            cred.setLocked(true);
        }
    }

    /**
     * Resets the {@code failedAttempts} counter to zero for the given username.
     * If the username is not found this method is a no-op.
     *
     * {@inheritDoc}
     */
    @Override
    public void resetFailedAttempts(String username) throws StorageException {
        UserCredential cred = credentials.get(username);
        if (cred != null) {
            cred.setFailedAttempts(0);
        }
    }

    /**
     * Stores a {@link UserCredential} directly into the in-memory map.
     *
     * {@inheritDoc}
     */
    @Override
    public void saveCredential(UserCredential cred) throws StorageException {
        credentials.put(cred.getUsername(), cred);
    }

    // ── Academic Calendar ─────────────────────────────────────────────────────

    private final Map<String, com.uams.model.AcademicCalendar> calendar = new HashMap<>();

    @Override
    public List<com.uams.model.AcademicCalendar> findAllCalendarEntries() throws StorageException {
        return new ArrayList<>(calendar.values());
    }

    @Override
    public Optional<com.uams.model.AcademicCalendar> findCalendarEntry(String courseId) throws StorageException {
        return Optional.ofNullable(calendar.get(courseId));
    }

    @Override
    public void saveOrUpdateCalendarEntry(com.uams.model.AcademicCalendar entry) throws StorageException {
        calendar.put(entry.getCourseId(), entry);
    }
}
