package com.uams.service;

import com.uams.exception.AuthException;
import com.uams.exception.StorageException;
import com.uams.exception.ValidationException;
import com.uams.model.AttendanceRecord;
import com.uams.model.AttendanceReport;
import com.uams.model.SessionContext;
import com.uams.model.enums.AttendanceStatus;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Service for recording and reporting student attendance.
 *
 * <p>Marking attendance is restricted to the faculty member assigned to the course.
 * Report queries are accessible to admins, the assigned faculty, and (for their own
 * records) students.
 *
 * <p>Attendance records follow upsert semantics on the composite key
 * {@code (studentId, courseId, date)}: marking attendance twice for the same triple
 * replaces the earlier status with the latest one.
 */
public interface AttendanceService {

    /**
     * Records or updates attendance for a set of students in a course on a given date.
     *
     * <p>The caller's session must belong to the faculty member assigned to {@code courseId}.
     * Each entry in {@code studentStatuses} maps a student ID to their attendance status.
     * Upsert semantics apply — existing records for the same {@code (studentId, courseId, date)}
     * are overwritten.
     *
     * @param ctx            the session context of the caller; must be the assigned faculty
     * @param courseId       the course for which attendance is being marked
     * @param date           the date of the class session
     * @param studentStatuses a map of student IDs to their {@link AttendanceStatus}
     * @throws ValidationException if {@code courseId}, {@code date}, or {@code studentStatuses}
     *                             is null or empty
     * @throws StorageException    if any record cannot be persisted
     * @throws AuthException       if the caller is not the faculty assigned to the course
     */
    void markAttendance(SessionContext ctx, String courseId, LocalDate date,
                        Map<String, AttendanceStatus> studentStatuses)
            throws ValidationException, StorageException, AuthException;

    /**
     * Returns all attendance records for the given course on the given date.
     *
     * @param courseId the course identifier
     * @param date     the class session date
     * @return a list of attendance records; never {@code null}, may be empty
     * @throws StorageException if the query fails
     */
    List<AttendanceRecord> getRecords(String courseId, LocalDate date) throws StorageException;

    /**
     * Generates an attendance report for a specific student in a specific course.
     *
     * @param studentId the student identifier
     * @param courseId  the course identifier
     * @return an {@link AttendanceReport} summarising the student's attendance in the course
     * @throws StorageException if the data cannot be retrieved
     */
    AttendanceReport reportForStudentCourse(String studentId, String courseId) throws StorageException;

    /**
     * Generates attendance reports for all students enrolled in the given course.
     *
     * <p>Returns one {@link AttendanceReport} per distinct student who has at least one
     * attendance record for the course.
     *
     * @param courseId the course identifier
     * @return a list of reports, one per student; never {@code null}, may be empty
     * @throws StorageException if the data cannot be retrieved
     */
    List<AttendanceReport> reportForCourse(String courseId) throws StorageException;

    /**
     * Generates attendance reports for a student across all their enrolled courses.
     *
     * <p>Returns one {@link AttendanceReport} per distinct course in which the student
     * has at least one attendance record.
     *
     * @param studentId the student identifier
     * @return a list of reports, one per course; never {@code null}, may be empty
     * @throws StorageException if the data cannot be retrieved
     */
    List<AttendanceReport> reportForStudent(String studentId) throws StorageException;

    /**
     * Exports a list of attendance reports to a CSV file at the specified path.
     *
     * <p>The CSV file will contain the following columns in order:
     * Student ID, Student Name, Course ID, Course Name, Total Classes,
     * Classes Attended, Percentage, Warning.
     *
     * @param reports    the list of reports to export; must not be {@code null}
     * @param outputPath the file system path where the CSV file should be written
     * @throws StorageException if the file cannot be created or written
     */
    void exportReportToCsv(List<AttendanceReport> reports, Path outputPath) throws StorageException;
}
