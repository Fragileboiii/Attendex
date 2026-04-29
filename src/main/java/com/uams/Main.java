package com.uams;

import com.uams.cli.AdminCLI;
import com.uams.cli.FacultyCLI;
import com.uams.cli.LoginCLI;
import com.uams.cli.StudentCLI;
import com.uams.seed.DataSeeder;
import com.uams.service.AttendanceService;
import com.uams.service.AuthService;
import com.uams.service.CourseService;
import com.uams.service.FacultyService;
import com.uams.service.StudentService;
import com.uams.service.impl.AttendanceServiceImpl;
import com.uams.service.impl.AuthServiceImpl;
import com.uams.service.impl.CourseServiceImpl;
import com.uams.service.impl.FacultyServiceImpl;
import com.uams.service.impl.StudentServiceImpl;
import com.uams.storage.StorageManager;
import com.uams.storage.csv.CsvStorageManager;
import com.uams.storage.jdbc.JdbcStorageManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.Scanner;

/**
 * Bootstrap entry point for the University Attendance Management System (UAMS).
 *
 * <p>Attempts to connect to a MySQL database via {@link JdbcStorageManager}. If the
 * JDBC connection fails (e.g., the database is unavailable or {@code db.properties} is
 * missing), the application falls back to CSV-based storage in a local {@code data}
 * directory. All services and CLI components are then wired together and the login
 * loop is started.
 */
public class Main {

    /**
     * Application entry point.
     *
     * <p>Bootstraps the storage layer, wires all services and CLI components, and
     * starts the interactive login loop. The method never returns normally — the
     * application runs until the JVM is terminated.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        // ── Storage layer ─────────────────────────────────────────────────────
        StorageManager storage;
        try {
            storage = new JdbcStorageManager();
        } catch (SQLException e) {
            System.err.println("WARN: JDBC unavailable, falling back to CSV storage: " + e.getMessage());
            try {
                Files.createDirectories(Path.of("data"));
            } catch (IOException ioEx) {
                System.err.println("ERROR: Could not create data directory: " + ioEx.getMessage());
                return;
            }
            storage = new CsvStorageManager(Path.of("data"));
        }

        // ── Optional seeding ──────────────────────────────────────────────────
        for (String arg : args) {
            if ("--seed".equals(arg)) {
                DataSeeder.seed(storage);
                System.out.println("Sample data seeded.");
                break;
            }
        }

        // ── Services ──────────────────────────────────────────────────────────
        AuthService auth = new AuthServiceImpl(storage);
        StudentService studentService = new StudentServiceImpl(auth, storage);
        FacultyService facultyService = new FacultyServiceImpl(auth, storage);
        CourseService courseService = new CourseServiceImpl(auth, storage);
        AttendanceService attendanceService = new AttendanceServiceImpl(auth, storage);

        // ── CLI components ────────────────────────────────────────────────────
        Scanner scanner = new Scanner(System.in);
        StudentCLI studentCLI = new StudentCLI(auth, attendanceService, scanner);
        FacultyCLI facultyCLI = new FacultyCLI(auth, attendanceService, scanner);
        AdminCLI adminCLI = new AdminCLI(auth, studentService, facultyService, courseService, attendanceService, storage, scanner);
        LoginCLI loginCLI = new LoginCLI(auth, adminCLI, facultyCLI, studentCLI, scanner);

        // ── Start ─────────────────────────────────────────────────────────────
        loginCLI.start();
    }
}
