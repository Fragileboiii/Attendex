package com.uams.model;

import com.uams.model.enums.AttendanceStatus;
import java.time.LocalDate;

/**
 * Represents a single attendance record for a student in a course on a specific date.
 * The composite key {@code (studentId, courseId, date)} is unique — upsert semantics apply.
 */
public class AttendanceRecord {

    /** Identifier of the student this record belongs to. */
    private String studentId;

    /** Identifier of the course this record belongs to. */
    private String courseId;

    /** The date of the class session. */
    private LocalDate date;

    /** The attendance status of the student for this session. */
    private AttendanceStatus status;

    /**
     * Constructs an AttendanceRecord with all fields.
     *
     * @param studentId unique student identifier
     * @param courseId  unique course identifier
     * @param date      date of the class session
     * @param status    attendance status (PRESENT or ABSENT)
     */
    public AttendanceRecord(String studentId, String courseId, LocalDate date, AttendanceStatus status) {
        this.studentId = studentId;
        this.courseId = courseId;
        this.date = date;
        this.status = status;
    }

    /** @return the student's identifier */
    public String getStudentId() {
        return studentId;
    }

    /** @param studentId the student's identifier */
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    /** @return the course's identifier */
    public String getCourseId() {
        return courseId;
    }

    /** @param courseId the course's identifier */
    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    /** @return the date of the class session */
    public LocalDate getDate() {
        return date;
    }

    /** @param date the date of the class session */
    public void setDate(LocalDate date) {
        this.date = date;
    }

    /** @return the attendance status */
    public AttendanceStatus getStatus() {
        return status;
    }

    /** @param status the attendance status */
    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "AttendanceRecord{" +
                "studentId='" + studentId + '\'' +
                ", courseId='" + courseId + '\'' +
                ", date=" + date +
                ", status=" + status +
                '}';
    }
}
