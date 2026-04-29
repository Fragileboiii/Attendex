package com.uams.cli;

import com.uams.exception.AuthException;
import com.uams.exception.StorageException;
import com.uams.model.AttendanceReport;
import com.uams.model.SessionContext;
import com.uams.service.AttendanceService;
import com.uams.service.AuthService;

import java.util.List;
import java.util.Scanner;

/**
 * CLI for students. Allows viewing personal attendance records across all enrolled courses.
 */
public class StudentCLI {

    private static final String[] MENU_OPTIONS = {
        "View My Attendance",
        "Logout"
    };

    private final AuthService auth;
    private final AttendanceService attendanceService;
    private final Scanner scanner;

    /**
     * Constructs a StudentCLI with the required dependencies.
     *
     * @param auth              the authentication service
     * @param attendanceService the attendance service
     * @param scanner           the shared input scanner
     */
    public StudentCLI(AuthService auth, AttendanceService attendanceService, Scanner scanner) {
        this.auth = auth;
        this.attendanceService = attendanceService;
        this.scanner = scanner;
    }

    /**
     * Starts the student menu loop for the given session. Returns when the user logs out.
     *
     * @param session the authenticated student session
     */
    public void start(SessionContext session) {
        while (true) {
            MenuHelper.printMenu("Student Menu", MENU_OPTIONS);
            int choice = MenuHelper.readInt(scanner, 1, MENU_OPTIONS.length);
            try {
                switch (choice) {
                    case 1:
                        List<AttendanceReport> reports =
                                attendanceService.reportForStudent(session.getUserId());
                        if (reports.isEmpty()) {
                            System.out.println("No attendance records found.");
                        } else {
                            reports.forEach(this::printReport);
                        }
                        break;
                    case 2:
                        auth.logout(session);
                        System.out.println("Logged out.");
                        return;
                }
            } catch (StorageException | AuthException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void printReport(AttendanceReport r) {
        System.out.println("---");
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
