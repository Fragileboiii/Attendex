package com.uams.seed;

import com.uams.exception.StorageException;
import com.uams.model.AttendanceRecord;
import com.uams.model.Course;
import com.uams.model.Faculty;
import com.uams.model.Student;
import com.uams.model.UserCredential;
import com.uams.model.enums.AttendanceStatus;
import com.uams.model.enums.Role;
import com.uams.storage.StorageManager;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;

/**
 * Utility class that populates a {@link StorageManager} with a fixed set of sample data.
 *
 * <p>Seeded data includes one admin credential, two faculty members, three students,
 * three courses, and attendance records spanning five dates (2024-01-15 through 2024-01-19).
 *
 * <p>This class is not instantiable; use the static {@link #seed(StorageManager)} method.
 */
public final class DataSeeder {

    private DataSeeder() {
        // utility class — no instances
    }

    /**
     * Seeds the given {@link StorageManager} with sample data.
     *
     * <p>The following data is created:
     * <ul>
     *   <li>1 admin credential (username: {@code admin}, password: {@code admin123})</li>
     *   <li>2 faculty members (F001 – Dr. Alice Smith / CSE, F002 – Prof. Bob Johnson / ECE)
     *       with corresponding credentials ({@code alice}, {@code bob})</li>
     *   <li>3 students (S001 Charlie Brown / CSE, S002 Diana Prince / CSE, S003 Eve Wilson / ECE)
     *       with corresponding credentials ({@code charlie}, {@code diana}, {@code eve})</li>
     *   <li>3 courses (CS101 Data Structures, CS102 Algorithms, EC101 Circuit Theory)</li>
     *   <li>Attendance records for 2024-01-15 through 2024-01-19</li>
     * </ul>
     *
     * <p>If any {@link StorageException} is thrown during seeding, a warning is printed to
     * {@code System.err} and the method returns without crashing the application.
     *
     * @param storage the storage manager to populate
     */
    public static void seed(StorageManager storage) {
        try {
            seedUsers(storage);
            seedFaculty(storage);
            seedStudents(storage);
            seedCourses(storage);
            seedAttendance(storage);
        } catch (StorageException e) {
            System.err.println("WARN: Data seeding failed: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static void seedUsers(StorageManager storage) throws StorageException {
        // Admin
        storage.saveCredential(new UserCredential(
                "admin",
                hashPassword("admin123"),
                Role.ADMIN,
                "ADMIN001",
                0,
                false
        ));

        // Faculty credentials
        storage.saveCredential(new UserCredential(
                "alice",
                hashPassword("faculty123"),
                Role.FACULTY,
                "F001",
                0,
                false
        ));
        storage.saveCredential(new UserCredential(
                "bob",
                hashPassword("faculty123"),
                Role.FACULTY,
                "F002",
                0,
                false
        ));

        // Student credentials
        storage.saveCredential(new UserCredential(
                "charlie",
                hashPassword("student123"),
                Role.STUDENT,
                "S001",
                0,
                false
        ));
        storage.saveCredential(new UserCredential(
                "diana",
                hashPassword("student123"),
                Role.STUDENT,
                "S002",
                0,
                false
        ));
        storage.saveCredential(new UserCredential(
                "eve",
                hashPassword("student123"),
                Role.STUDENT,
                "S003",
                0,
                false
        ));
    }

    private static void seedFaculty(StorageManager storage) throws StorageException {
        storage.saveFaculty(new Faculty("F001", "Dr. Alice Smith", "CSE"));
        storage.saveFaculty(new Faculty("F002", "Prof. Bob Johnson", "ECE"));
    }

    private static void seedStudents(StorageManager storage) throws StorageException {
        storage.saveStudent(new Student("S001", "Charlie Brown", "CSE", 2, 3));
        storage.saveStudent(new Student("S002", "Diana Prince", "CSE", 2, 3));
        storage.saveStudent(new Student("S003", "Eve Wilson", "ECE", 1, 2));
    }

    private static void seedCourses(StorageManager storage) throws StorageException {
        storage.saveCourse(new Course("CS101", "Data Structures", "CSE", "F001"));
        storage.saveCourse(new Course("CS102", "Algorithms", "CSE", "F001"));
        storage.saveCourse(new Course("EC101", "Circuit Theory", "ECE", "F002"));
    }

    private static void seedAttendance(StorageManager storage) throws StorageException {
        LocalDate[] dates = {
            LocalDate.of(2024, 1, 15),
            LocalDate.of(2024, 1, 16),
            LocalDate.of(2024, 1, 17),
            LocalDate.of(2024, 1, 18),
            LocalDate.of(2024, 1, 19)
        };

        // CS101: S001 and S002 attend all 5 days
        for (LocalDate date : dates) {
            storage.saveOrUpdateAttendance(new AttendanceRecord("S001", "CS101", date, AttendanceStatus.PRESENT));
            storage.saveOrUpdateAttendance(new AttendanceRecord("S002", "CS101", date, AttendanceStatus.PRESENT));
        }

        // CS102: S001 present on 01-15, 01-16, 01-17; absent on 01-18, 01-19
        storage.saveOrUpdateAttendance(new AttendanceRecord("S001", "CS102", dates[0], AttendanceStatus.PRESENT));
        storage.saveOrUpdateAttendance(new AttendanceRecord("S001", "CS102", dates[1], AttendanceStatus.PRESENT));
        storage.saveOrUpdateAttendance(new AttendanceRecord("S001", "CS102", dates[2], AttendanceStatus.PRESENT));
        storage.saveOrUpdateAttendance(new AttendanceRecord("S001", "CS102", dates[3], AttendanceStatus.ABSENT));
        storage.saveOrUpdateAttendance(new AttendanceRecord("S001", "CS102", dates[4], AttendanceStatus.ABSENT));

        // CS102: S002 attends all 5 days
        for (LocalDate date : dates) {
            storage.saveOrUpdateAttendance(new AttendanceRecord("S002", "CS102", date, AttendanceStatus.PRESENT));
        }

        // EC101: S003 present on 01-15, 01-16; absent on 01-17, 01-18, 01-19
        storage.saveOrUpdateAttendance(new AttendanceRecord("S003", "EC101", dates[0], AttendanceStatus.PRESENT));
        storage.saveOrUpdateAttendance(new AttendanceRecord("S003", "EC101", dates[1], AttendanceStatus.PRESENT));
        storage.saveOrUpdateAttendance(new AttendanceRecord("S003", "EC101", dates[2], AttendanceStatus.ABSENT));
        storage.saveOrUpdateAttendance(new AttendanceRecord("S003", "EC101", dates[3], AttendanceStatus.ABSENT));
        storage.saveOrUpdateAttendance(new AttendanceRecord("S003", "EC101", dates[4], AttendanceStatus.ABSENT));
    }

    /**
     * Computes the SHA-256 hex digest of the given password string.
     *
     * @param password the plain-text password to hash
     * @return lowercase hex-encoded SHA-256 digest
     */
    private static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(hashBytes.length * 2);
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
