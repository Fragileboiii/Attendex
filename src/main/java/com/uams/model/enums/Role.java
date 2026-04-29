package com.uams.model.enums;

/**
 * Represents the role of a user in the University Attendance Management System.
 * Roles determine what actions a user is permitted to perform.
 */
public enum Role {
    /** System administrator with full CRUD access to students, faculty, and courses. */
    ADMIN,

    /** Faculty member who can mark and view attendance for their assigned courses. */
    FACULTY,

    /** Student who can view their own attendance records. */
    STUDENT
}
