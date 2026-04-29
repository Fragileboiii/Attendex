package com.uams.cli;

import com.uams.exception.AuthException;
import com.uams.exception.StorageException;
import com.uams.exception.ValidationException;
import com.uams.model.AttendanceRecord;
import com.uams.model.AttendanceReport;
import com.uams.model.SessionContext;
import com.uams.model.enums.AttendanceStatus;
import com.uams.service.AttendanceService;
import com.uams.service.AuthService;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * CLI for faculty members. Allows marking attendance, viewing records,
 * generating course reports, and exporting reports to CSV.
 */
public class FacultyCLI {

    private static final String[] MENU_OPTIONS = {
        "Mark Attendance",
        "View Attendance Records",
        "Generate Course Report",
        "Export Report to CSV",
        "Logout"
    };

    private final AuthService auth;
    private final AttendanceService attendanceService;
    private final Scanner scanner;

    /**
     * Constructs a FacultyCLI with the required dependencies.
     *
     * @param auth              the authentication service
     * @param attendanceService the attendance service
     * @param scanner           the shared input scanner
     */
    public FacultyCLI(AuthService auth, AttendanceService attendanceService, Scanner scanner) {
        this.auth = auth;
        this.attendanceService = attendanceService;
        this.scanner = scanner;
    }

    /**
     * Starts the faculty menu loop for the given session. Returns when the user logs out.
     *
     * @param session the authenticated faculty session
     */
    public void start(SessionContext session) {
        while (true) {
            MenuHelper.printMenu("Faculty Menu", MENU_OPTIONS);
            int choice = MenuHelper.readInt(scanner, 1, MENU_OPTIONS.length);
            try {
                switch (choice) {
                    case 1: markAttendance(session);    break;
                    case 2: viewRecords();              break;
                    case 3: generateCourseReport();     break;
                    case 4: exportReportToCsv();        break;
                    case 5:
                        auth.logout(session);
                        System.out.println("Logged out.");
                        return;
                }
            } catch (ValidationException | StorageException | AuthException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void markAttendance(SessionContext session)
            throws ValidationException, StorageException, AuthException {
        String courseId = MenuHelper.readNonEmpty(scanner, "Course ID: ");
        String dateStr  = MenuHelper.readNonEmpty(scanner, "Date (yyyy-MM-dd): ");
        LocalDate date  = MenuHelper.parseDate(dateStr);

        Map<String, AttendanceStatus> statuses = new HashMap<>();
        while (true) {
            System.out.print("Enter student ID (or 'done' to finish): ");
            String studentId = scanner.nextLine().trim();
            if ("done".equalsIgnoreCase(studentId)) break;
            if (studentId.isEmpty()) continue;

            System.out.print("Status (PRESENT/ABSENT): ");
            String statusStr = scanner.nextLine().trim().toUpperCase();
            try {
                AttendanceStatus status = AttendanceStatus.valueOf(statusStr);
                statuses.put(studentId, status);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid status. Use PRESENT or ABSENT.");
            }
        }

        if (statuses.isEmpty()) {
            System.out.println("No attendance entries provided.");
            return;
        }

        attendanceService.markAttendance(session, courseId, date, statuses);
        System.out.println("Attendance marked for " + statuses.size() + " student(s).");
    }

    private void viewRecords() throws StorageException {
        String courseId = MenuHelper.readNonEmpty(scanner, "Course ID: ");
        String dateStr  = MenuHelper.readNonEmpty(scanner, "Date (yyyy-MM-dd): ");
        LocalDate date  = MenuHelper.parseDate(dateStr);

        List<AttendanceRecord> records = attendanceService.getRecords(courseId, date);
        if (records.isEmpty()) {
            System.out.println("No records found.");
        } else {
            records.forEach(System.out::println);
        }
    }

    private void generateCourseReport() throws StorageException {
        String courseId = MenuHelper.readNonEmpty(scanner, "Course ID: ");
        List<AttendanceReport> reports = attendanceService.reportForCourse(courseId);
        if (reports.isEmpty()) {
            System.out.println("No attendance records found.");
        } else {
            reports.forEach(this::printReport);
        }
    }

    private void exportReportToCsv() throws StorageException {
        String courseId = MenuHelper.readNonEmpty(scanner, "Course ID: ");
        List<AttendanceReport> reports = attendanceService.reportForCourse(courseId);
        String filePath = MenuHelper.readNonEmpty(scanner, "Output file path: ");
        attendanceService.exportReportToCsv(reports, Path.of(filePath));
        System.out.println("Report exported to " + filePath);
    }

    private void printReport(AttendanceReport r) {
        System.out.println("---");
        System.out.println("Student:          " + r.getStudentId() + " - " + r.getStudentName());
        System.out.println("Course:           " + r.getCourseId() + " - " + r.getCourseName());
        System.out.println("Total Classes:    " + r.getTotalClasses());
        System.out.println("Classes Attended: " + r.getClassesAttended());
        System.out.printf ("Percentage:       %.2f%%%n", r.getPercentage());
        if (r.getPlannedClasses() > 0) {
            int remaining = r.getPlannedClasses() - r.getTotalClasses();
            System.out.println("Planned Classes:  " + r.getPlannedClasses() + " | Remaining: " + remaining);
        }
        if (r.isLowAttendanceWarning()) {
            System.out.println("WARNING: Low attendance (below 75%)");
            System.out.println("Classes needed to reach 75%: " + r.getClassesNeededFor75());
            if (r.getPlannedClasses() > 0) {
                System.out.println("Future classes to attend (to hit 75% by semester end): "
                        + r.getClassesNeededInFuture());
            }
        }
    }
}
