package com.uams.service.impl;

import com.opencsv.CSVWriter;
import com.uams.exception.AuthException;
import com.uams.exception.StorageException;
import com.uams.exception.ValidationException;
import com.uams.model.AcademicCalendar;
import com.uams.model.AttendanceRecord;
import com.uams.model.AttendanceReport;
import com.uams.model.SessionContext;
import com.uams.model.enums.AttendanceStatus;
import com.uams.model.enums.Role;
import com.uams.service.AttendanceService;
import com.uams.service.AuthService;
import com.uams.storage.StorageManager;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Default implementation of {@link AttendanceService}.
 *
 * <p>Marking attendance is restricted to the faculty member assigned to the course.
 * Report generation is open to any caller with a valid session. CSV export uses
 * OpenCSV's {@link CSVWriter} and wraps any {@link IOException} in a
 * {@link StorageException}.
 */
public class AttendanceServiceImpl implements AttendanceService {

    private final AuthService auth;
    private final StorageManager storage;

    /**
     * Constructs an {@code AttendanceServiceImpl} with the required dependencies.
     *
     * @param auth    the authentication service used for role enforcement
     * @param storage the storage manager used for persistence and lookups
     */
    public AttendanceServiceImpl(AuthService auth, StorageManager storage) {
        this.auth = auth;
        this.storage = storage;
    }

    /**
     * Records or updates attendance for a set of students in a course on a given date.
     *
     * <p>Requires the {@code FACULTY} role. The caller's session must belong to the
     * faculty member assigned to the course. Each entry in {@code studentStatuses} is
     * persisted via upsert semantics.
     *
     * @param ctx             the session context of the caller; must be the assigned faculty
     * @param courseId        the course for which attendance is being marked
     * @param date            the date of the class session
     * @param studentStatuses a map of student IDs to their {@link AttendanceStatus}
     * @throws ValidationException if {@code courseId} is blank, or {@code date} or
     *                             {@code studentStatuses} is null/empty
     * @throws StorageException    if the course is not found or a record cannot be persisted
     * @throws AuthException       if the caller is not the faculty assigned to the course
     */
    @Override
    public void markAttendance(SessionContext ctx, String courseId, LocalDate date,
                               Map<String, AttendanceStatus> studentStatuses)
            throws ValidationException, StorageException, AuthException {
        auth.assertRole(ctx, Role.FACULTY);

        if (courseId == null || courseId.isBlank()) {
            throw new ValidationException("Course ID is required.");
        }
        if (date == null) {
            throw new ValidationException("Date is required.");
        }
        if (studentStatuses == null || studentStatuses.isEmpty()) {
            throw new ValidationException("Student statuses must not be null or empty.");
        }

        var course = storage.findCourse(courseId)
                .orElseThrow(() -> new StorageException("Course not found: " + courseId));

        if (!ctx.getUserId().equals(course.getFacultyId())) {
            throw new AuthException("You are not authorized to mark attendance for this course.");
        }

        for (Map.Entry<String, AttendanceStatus> entry : studentStatuses.entrySet()) {
            storage.saveOrUpdateAttendance(
                    new AttendanceRecord(entry.getKey(), courseId, date, entry.getValue()));
        }
    }

    /**
     * Returns all attendance records for the given course on the given date.
     *
     * @param courseId the course identifier
     * @param date     the class session date
     * @return a list of attendance records; never {@code null}, may be empty
     * @throws StorageException if the query fails
     */
    @Override
    public List<AttendanceRecord> getRecords(String courseId, LocalDate date)
            throws StorageException {
        return storage.findAttendance(courseId, date);
    }

    /**
     * Generates an attendance report for a specific student in a specific course.
     *
     * <p>{@code totalClasses} is the count of distinct session dates across all students
     * in the course (i.e., the number of sessions held). {@code classesAttended} is the
     * count of {@code PRESENT} records for this student. The percentage is rounded to
     * 2 decimal places using {@code Math.round(value * 100.0) / 100.0}.
     *
     * @param studentId the student identifier
     * @param courseId  the course identifier
     * @return an {@link AttendanceReport} summarising the student's attendance
     * @throws StorageException if the data cannot be retrieved
     */
    @Override
    public AttendanceReport reportForStudentCourse(String studentId, String courseId)
            throws StorageException {
        List<AttendanceRecord> allCourseRecords = storage.findAttendanceByCourse(courseId);

        // Distinct dates across all students = total sessions held
        Set<LocalDate> distinctDates = allCourseRecords.stream()
                .map(AttendanceRecord::getDate)
                .collect(Collectors.toSet());
        int totalClasses = distinctDates.size();

        // PRESENT records for this student in this course
        long classesAttended = allCourseRecords.stream()
                .filter(r -> studentId.equals(r.getStudentId()))
                .filter(r -> AttendanceStatus.PRESENT == r.getStatus())
                .count();

        double percentage = totalClasses == 0
                ? 0.0
                : Math.round((classesAttended / (double) totalClasses) * 100.0 * 100.0) / 100.0;

        boolean lowAttendanceWarning = percentage < 75.0;

        String studentName = storage.findStudent(studentId)
                .map(s -> s.getName())
                .orElse("Unknown");

        String courseName = storage.findCourse(courseId)
                .map(c -> c.getCourseName())
                .orElse("Unknown");

        int plannedClasses = storage.findCalendarEntry(courseId)
                .map(AcademicCalendar::getTotalPlannedClasses)
                .orElse(0);

        return new AttendanceReport(
                studentId, studentName,
                courseId, courseName,
                totalClasses, (int) classesAttended,
                percentage, lowAttendanceWarning, plannedClasses);
    }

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
    @Override
    public List<AttendanceReport> reportForCourse(String courseId) throws StorageException {
        List<AttendanceRecord> allRecords = storage.findAttendanceByCourse(courseId);

        Set<String> studentIds = allRecords.stream()
                .map(AttendanceRecord::getStudentId)
                .collect(Collectors.toSet());

        List<AttendanceReport> reports = new ArrayList<>();
        for (String studentId : studentIds) {
            reports.add(reportForStudentCourse(studentId, courseId));
        }
        return reports;
    }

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
    @Override
    public List<AttendanceReport> reportForStudent(String studentId) throws StorageException {
        List<AttendanceRecord> allRecords = storage.findAttendanceByStudent(studentId);

        Set<String> courseIds = allRecords.stream()
                .map(AttendanceRecord::getCourseId)
                .collect(Collectors.toSet());

        List<AttendanceReport> reports = new ArrayList<>();
        for (String courseId : courseIds) {
            reports.add(reportForStudentCourse(studentId, courseId));
        }
        return reports;
    }

    /**
     * Exports a list of attendance reports to a CSV file at the specified path.
     *
     * <p>Writes a header row followed by one data row per report. The columns are:
     * Student ID, Student Name, Course ID, Course Name, Total Classes,
     * Classes Attended, Percentage, Warning.
     *
     * @param reports    the list of reports to export; must not be {@code null}
     * @param outputPath the file system path where the CSV file should be written
     * @throws StorageException if the file cannot be created or written
     */
    @Override
    public void exportReportToCsv(List<AttendanceReport> reports, Path outputPath)
            throws StorageException {
        try (CSVWriter writer = new CSVWriter(new FileWriter(outputPath.toFile()))) {
            writer.writeNext(new String[]{
                    "Student ID", "Student Name", "Course ID", "Course Name",
                    "Total Classes", "Classes Attended", "Percentage", "Warning",
                    "Classes Needed for 75%", "Planned Classes", "Future Classes Needed"
            });
            for (AttendanceReport r : reports) {
                writer.writeNext(new String[]{
                        r.getStudentId(),
                        r.getStudentName(),
                        r.getCourseId(),
                        r.getCourseName(),
                        String.valueOf(r.getTotalClasses()),
                        String.valueOf(r.getClassesAttended()),
                        String.valueOf(r.getPercentage()),
                        String.valueOf(r.isLowAttendanceWarning()),
                        String.valueOf(r.getClassesNeededFor75()),
                        String.valueOf(r.getPlannedClasses()),
                        String.valueOf(r.getClassesNeededInFuture())
                });
            }
        } catch (IOException e) {
            throw new StorageException("Failed to export report to CSV: " + outputPath, e);
        }
    }
}
