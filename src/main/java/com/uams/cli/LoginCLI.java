package com.uams.cli;

import com.uams.exception.AuthException;
import com.uams.model.SessionContext;
import com.uams.service.AuthService;

import java.util.Scanner;

/**
 * CLI entry point that handles user login and dispatches to the appropriate role-specific CLI.
 * Loops indefinitely until the JVM is terminated, re-prompting after failed login attempts.
 */
public class LoginCLI {

    private final AuthService auth;
    private final AdminCLI adminCLI;
    private final FacultyCLI facultyCLI;
    private final StudentCLI studentCLI;
    private final Scanner scanner;

    /**
     * Constructs a LoginCLI with all required dependencies.
     *
     * @param auth        the authentication service
     * @param adminCLI    the admin CLI to dispatch to on ADMIN login
     * @param facultyCLI  the faculty CLI to dispatch to on FACULTY login
     * @param studentCLI  the student CLI to dispatch to on STUDENT login
     * @param scanner     the shared input scanner
     */
    public LoginCLI(AuthService auth, AdminCLI adminCLI, FacultyCLI facultyCLI,
                    StudentCLI studentCLI, Scanner scanner) {
        this.auth = auth;
        this.adminCLI = adminCLI;
        this.facultyCLI = facultyCLI;
        this.studentCLI = studentCLI;
        this.scanner = scanner;
    }

    /**
     * Starts the login loop. Prompts for credentials, authenticates, and dispatches
     * to the appropriate role CLI. Re-prompts on authentication failure.
     */
    public void start() {
        while (true) {
            System.out.println("\n=== University Attendance Management System ===");
            System.out.print("Username: ");
            String username = scanner.nextLine().trim();
            System.out.print("Password: ");
            String password = scanner.nextLine().trim();

            try {
                SessionContext session = auth.login(username, password);
                switch (session.getRole()) {
                    case ADMIN:
                        adminCLI.start(session);
                        break;
                    case FACULTY:
                        facultyCLI.start(session);
                        break;
                    case STUDENT:
                        studentCLI.start(session);
                        break;
                }
            } catch (AuthException e) {
                System.out.println("Login failed: " + e.getMessage());
            }
        }
    }
}
