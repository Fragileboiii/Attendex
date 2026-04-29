package com.uams.cli;

import com.uams.exception.AuthException;
import com.uams.exception.StorageException;
import com.uams.exception.ValidationException;
import com.uams.model.AcademicCalendar;
import com.uams.model.AttendanceReport;
import com.uams.model.Course;
import com.uams.model.Faculty;
import com.uams.model.SessionContext;
import com.uams.model.Student;
import com.uams.service.AttendanceService;
import com.uams.service.AuthService;
import com.uams.service.CourseService;
import com.uams.service.FacultyService;
import com.uams.service.StudentService;
import com.uams.storage.StorageManager;

import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * CLI for administrators. Provides full CRUD over students, faculty, and courses,
 * plus attendance reporting and CSV export.
 */
public class AdminCLI {

    private static final String[] MENU_OPTIONS = {
        "Add Student",
        "Update Student",
        "Delete Student",
        "Search Students",
        "Add Faculty",
        "Remove Faculty",
        "Add Course",
        "Update Course",
        "Delete Course",
        "Assign Faculty to Course",
        "List Courses by Department",
        "Generate Course Attendance Report",
        "Generate Student Attendance Report",
        "Export Report to CSV",
        "View Academic Calendar",
        "Set Course Planned Classes",
        "Logout"
    };

    private final AuthService auth;
    private final StudentService studentService;
    private final FacultyService facultyService;
    private final CourseService courseService;
    private final AttendanceService attendanceService;
    private final StorageManager storage;
    private final Scanner scanner;

    public AdminCLI(AuthService auth, StudentService studentService, FacultyService facultyService,
                    CourseService courseService, AttendanceService attendanceService,
                    StorageManager storage, Scanner scanner) {
        this.auth = auth;
        this.studentService = studentService;
        this.facultyService = facultyService;
        this.courseService = courseService;
        this.attendanceService = attendanceService;
        this.storage = storage;
        this.scanner = scanner;
    }

    /**
     * Starts the admin menu loop for the given session. Returns when the user logs out.
     *
     * @param session the authenticated admin session
     */
    public void start(SessionContext session) {
        while (true) {
            MenuHelper.printMenu("Admin Menu", MENU_OPTIONS);
            int choice = MenuHelper.readInt(scanner, 1, MENU_OPTIONS.length);
            try {
                switch (choice) {
                    case 1:  addStudent(session);                    break;
                    case 2:  updateStudent(session);                 break;
                    case 3:  deleteStudent(session);                 break;
                    case 4:  searchStudents();                       break;
                    case 5:  addFaculty(session);                    break;
                    case 6:  removeFaculty(session);                 break;
                    case 7:  addCourse(session);                     break;
                    case 8:  updateCourse(session);                  break;
                    case 9:  deleteCourse(session);                  break;
                    case 10: assignFaculty(session);                 break;
                    case 11: listCoursesByDepartment();              break;
                    case 12: generateCourseReport();                 break;
                    case 13: generateStudentReport();                break;
                    case 14: exportReportToCsv();                    break;
                    case 15: viewAcademicCalendar();                 break;
                    case 16: setPlannedClasses();                    break;
                    case 17:
                        auth.logout(session);
                        System.out.println("Logged out.");
                        return;
                }
            } catch (ValidationException | StorageException | AuthException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // ── Student operations ────────────────────────────────────────────────────

    private void addStudent(SessionContext session) throws ValidationException, StorageException {
        String id   = MenuHelper.readNonEmpty(scanner, "Student ID: ");
        String name = MenuHelper.readNonEmpty(scanner, "Name: ");
        String dept = MenuHelper.readNonEmpty(scanner, "Department: ");
        System.out.print("Year: ");
        int year = MenuHelper.readInt(scanner, 1, Integer.MAX_VALUE);
        System.out.print("Semester: ");
        int sem  = MenuHelper.readInt(scanner, 1, Integer.MAX_VALUE);
        studentService.addStudent(session, new Student(id, name, dept, year, sem));
        System.out.println("Student added.");
    }

    private void updateStudent(SessionContext session) throws ValidationException, StorageException {
        String id   = MenuHelper.readNonEmpty(scanner, "Student ID to update: ");
        String name = MenuHelper.readNonEmpty(scanner, "New Name: ");
        String dept = MenuHelper.readNonEmpty(scanner, "New Department: ");
        System.out.print("New Year: ");
        int year = MenuHelper.readInt(scanner, 1, Integer.MAX_VALUE);
        System.out.print("New Semester: ");
        int sem  = MenuHelper.readInt(scanner, 1, Integer.MAX_VALUE);
        studentService.updateStudent(session, id, new Student(id, name, dept, year, sem));
        System.out.println("Student updated.");
    }

    private void deleteStudent(SessionContext session) throws StorageException {
        String id = MenuHelper.readNonEmpty(scanner, "Student ID to delete: ");
        studentService.deleteStudent(session, id);
        System.out.println("Student deleted.");
    }

    private void searchStudents() throws StorageException {
        String query = MenuHelper.readNonEmpty(scanner, "Search (name or department): ");
        List<Student> results = studentService.search(query);
        if (results.isEmpty()) {
            System.out.println("No students found.");
        } else {
            results.forEach(System.out::println);
        }
    }

    // ── Faculty operations ────────────────────────────────────────────────────

    private void addFaculty(SessionContext session) throws ValidationException, StorageException {
        String id   = MenuHelper.readNonEmpty(scanner, "Faculty ID: ");
        String name = MenuHelper.readNonEmpty(scanner, "Name: ");
        String dept = MenuHelper.readNonEmpty(scanner, "Department: ");
        facultyService.addFaculty(session, new Faculty(id, name, dept));
        System.out.println("Faculty added.");
    }

    private void removeFaculty(SessionContext session) throws StorageException {
        String id = MenuHelper.readNonEmpty(scanner, "Faculty ID to remove: ");
        facultyService.removeFaculty(session, id);
        System.out.println("Faculty removed.");
    }

    // ── Course operations ─────────────────────────────────────────────────────

    private void addCourse(SessionContext session) throws ValidationException, StorageException {
        String id   = MenuHelper.readNonEmpty(scanner, "Course ID: ");
        String name = MenuHelper.readNonEmpty(scanner, "Course Name: ");
        String dept = MenuHelper.readNonEmpty(scanner, "Department: ");
        System.out.print("Faculty ID (leave blank if unassigned): ");
        String facultyId = scanner.nextLine().trim();
        courseService.addCourse(session, new Course(id, name, dept, facultyId.isEmpty() ? null : facultyId));
        System.out.println("Course added.");
    }

    private void updateCourse(SessionContext session) throws ValidationException, StorageException {
        String id   = MenuHelper.readNonEmpty(scanner, "Course ID to update: ");
        String name = MenuHelper.readNonEmpty(scanner, "New Course Name: ");
        String dept = MenuHelper.readNonEmpty(scanner, "New Department: ");
        System.out.print("New Faculty ID (leave blank to keep unassigned): ");
        String facultyId = scanner.nextLine().trim();
        courseService.updateCourse(session, id, new Course(id, name, dept, facultyId.isEmpty() ? null : facultyId));
        System.out.println("Course updated.");
    }

    private void deleteCourse(SessionContext session) throws StorageException {
        String id = MenuHelper.readNonEmpty(scanner, "Course ID to delete: ");
        courseService.deleteCourse(session, id);
        System.out.println("Course deleted.");
    }

    private void assignFaculty(SessionContext session) throws StorageException {
        String courseId  = MenuHelper.readNonEmpty(scanner, "Course ID: ");
        String facultyId = MenuHelper.readNonEmpty(scanner, "Faculty ID: ");
        courseService.assignFaculty(session, courseId, facultyId);
        System.out.println("Faculty assigned.");
    }

    private void listCoursesByDepartment() throws StorageException {
        String dept = MenuHelper.readNonEmpty(scanner, "Department: ");
        List<Course> courses = courseService.listByDepartment(dept);
        if (courses.isEmpty()) {
            System.out.println("No courses found.");
        } else {
            courses.forEach(System.out::println);
        }
    }

    // ── Attendance reports ────────────────────────────────────────────────────

    private void generateCourseReport() throws StorageException {
        String courseId = MenuHelper.readNonEmpty(scanner, "Course ID: ");
        List<AttendanceReport> reports = attendanceService.reportForCourse(courseId);
        if (reports.isEmpty()) {
            System.out.println("No attendance records found.");
        } else {
            reports.forEach(this::printReport);
        }
    }

    private void generateStudentReport() throws StorageException {
        String studentId = MenuHelper.readNonEmpty(scanner, "Student ID: ");
        List<AttendanceReport> reports = attendanceService.reportForStudent(studentId);
        if (reports.isEmpty()) {
            System.out.println("No attendance records found.");
        } else {
            reports.forEach(this::printReport);
        }
    }

    private void exportReportToCsv() throws StorageException {
        System.out.println("Export by: 1. Course  2. Student");
        System.out.print("Enter choice: ");
        int type = MenuHelper.readInt(scanner, 1, 2);
        List<AttendanceReport> reports;
        if (type == 1) {
            String courseId = MenuHelper.readNonEmpty(scanner, "Course ID: ");
            reports = attendanceService.reportForCourse(courseId);
        } else {
            String studentId = MenuHelper.readNonEmpty(scanner, "Student ID: ");
            reports = attendanceService.reportForStudent(studentId);
        }
        String filePath = MenuHelper.readNonEmpty(scanner, "Output file path: ");
        attendanceService.exportReportToCsv(reports, Path.of(filePath));
        System.out.println("Report exported to " + filePath);
    }

    /**
     * Prints all fields of an {@link AttendanceReport}, including a low-attendance warning if applicable.
     *
     * @param r the report to print
     */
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

    private void viewAcademicCalendar() throws StorageException {
        List<AcademicCalendar> entries = storage.findAllCalendarEntries();
        if (entries.isEmpty()) {
            System.out.println("No academic calendar entries found.");
        } else {
            System.out.println("=== Academic Calendar ===");
            entries.forEach(e -> System.out.println("  " + e));
        }
    }

    private void setPlannedClasses() throws StorageException {
        String courseId = MenuHelper.readNonEmpty(scanner, "Course ID: ");
        String courseName = MenuHelper.readNonEmpty(scanner, "Course Name: ");
        System.out.print("Total Planned Classes: ");
        int total = MenuHelper.readInt(scanner, 1, Integer.MAX_VALUE);
        storage.saveOrUpdateCalendarEntry(new AcademicCalendar(courseId, courseName, total));
        System.out.println("Academic calendar updated.");
    }
}
