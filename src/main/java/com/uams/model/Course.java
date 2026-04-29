package com.uams.model;

/**
 * Represents a course offered by the university.
 */
public class Course {

    /** Unique identifier for the course. */
    private String courseId;

    /** Display name of the course. */
    private String courseName;

    /** Department that offers this course. */
    private String department;

    /** Identifier of the faculty member assigned to this course; may be null if unassigned. */
    private String facultyId;

    /**
     * Constructs a Course with all fields.
     *
     * @param courseId   unique course identifier
     * @param courseName display name of the course
     * @param department department offering the course
     * @param facultyId  faculty member assigned to the course, or {@code null} if unassigned
     */
    public Course(String courseId, String courseName, String department, String facultyId) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.department = department;
        this.facultyId = facultyId;
    }

    /** @return the course's unique identifier */
    public String getCourseId() {
        return courseId;
    }

    /** @param courseId the course's unique identifier */
    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    /** @return the course's display name */
    public String getCourseName() {
        return courseName;
    }

    /** @param courseName the course's display name */
    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    /** @return the department offering this course */
    public String getDepartment() {
        return department;
    }

    /** @param department the department offering this course */
    public void setDepartment(String department) {
        this.department = department;
    }

    /**
     * @return the faculty member's ID assigned to this course, or {@code null} if unassigned
     */
    public String getFacultyId() {
        return facultyId;
    }

    /**
     * @param facultyId the faculty member's ID to assign, or {@code null} to unassign
     */
    public void setFacultyId(String facultyId) {
        this.facultyId = facultyId;
    }

    @Override
    public String toString() {
        return "Course{" +
                "courseId='" + courseId + '\'' +
                ", courseName='" + courseName + '\'' +
                ", department='" + department + '\'' +
                ", facultyId='" + facultyId + '\'' +
                '}';
    }
}
