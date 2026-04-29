package com.uams.model;

/**
 * Represents a computed attendance report for a student in a specific course.
 * This is a read-only summary object — no setters are provided.
 */
public class AttendanceReport {

    /** Identifier of the student. */
    private final String studentId;

    /** Full name of the student. */
    private final String studentName;

    /** Identifier of the course. */
    private final String courseId;

    /** Display name of the course. */
    private final String courseName;

    /** Total number of class sessions held for the course. */
    private final int totalClasses;

    /** Number of sessions the student was marked PRESENT. */
    private final int classesAttended;

    /** Attendance percentage, rounded to 2 decimal places. */
    private final double percentage;

    /** {@code true} if the attendance percentage is below 75.0. */
    private final boolean lowAttendanceWarning;

    /**
     * Number of consecutive classes the student must attend (without any absence)
     * to reach 75% attendance. 0 if already at or above 75%.
     */
    private final int classesNeededFor75;

    /**
     * Total planned classes for the course per the academic calendar.
     * 0 if no calendar entry exists.
     */
    private final int plannedClasses;

    /**
     * Number of future (remaining) classes the student must attend to reach 75%
     * by end of semester, based on the academic calendar. 0 if already on track
     * or no calendar data available.
     */
    private final int classesNeededInFuture;

    /**
     * Constructs an AttendanceReport with all fields.
     *
     * @param studentId            student identifier
     * @param studentName          student's full name
     * @param courseId             course identifier
     * @param courseName           course display name
     * @param totalClasses         total class sessions held so far
     * @param classesAttended      sessions the student attended
     * @param percentage           attendance percentage (rounded to 2 dp)
     * @param lowAttendanceWarning {@code true} if percentage &lt; 75.0
     * @param plannedClasses       total planned classes per academic calendar (0 if unknown)
     */
    public AttendanceReport(String studentId, String studentName, String courseId,
                            String courseName, int totalClasses, int classesAttended,
                            double percentage, boolean lowAttendanceWarning, int plannedClasses) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.courseId = courseId;
        this.courseName = courseName;
        this.totalClasses = totalClasses;
        this.classesAttended = classesAttended;
        this.percentage = percentage;
        this.lowAttendanceWarning = lowAttendanceWarning;
        this.plannedClasses = plannedClasses;

        // classesNeededFor75: min n such that (attended+n)/(total+n) >= 0.75
        if (percentage >= 75.0) {
            this.classesNeededFor75 = 0;
        } else {
            int n = (int) Math.ceil((0.75 * totalClasses - classesAttended) / 0.25);
            this.classesNeededFor75 = Math.max(0, n);
        }

        // classesNeededInFuture: based on remaining classes in the semester
        // remaining = plannedClasses - totalClasses (classes not yet held)
        // need: (attended + x) / plannedClasses >= 0.75, where x <= remaining
        int remaining = plannedClasses - totalClasses;
        if (plannedClasses <= 0 || remaining <= 0) {
            this.classesNeededInFuture = 0;
        } else {
            double needed = 0.75 * plannedClasses - classesAttended;
            if (needed <= 0) {
                this.classesNeededInFuture = 0;
            } else {
                this.classesNeededInFuture = (int) Math.ceil(needed);
            }
        }
    }

    /** @return the student's identifier */
    public String getStudentId() {
        return studentId;
    }

    /** @return the student's full name */
    public String getStudentName() {
        return studentName;
    }

    /** @return the course's identifier */
    public String getCourseId() {
        return courseId;
    }

    /** @return the course's display name */
    public String getCourseName() {
        return courseName;
    }

    /** @return total number of class sessions held */
    public int getTotalClasses() {
        return totalClasses;
    }

    /** @return number of sessions the student attended */
    public int getClassesAttended() {
        return classesAttended;
    }

    /** @return attendance percentage rounded to 2 decimal places */
    public double getPercentage() {
        return percentage;
    }

    /** @return {@code true} if attendance percentage is below 75.0 */
    public boolean isLowAttendanceWarning() {
        return lowAttendanceWarning;
    }

    /**
     * @return number of consecutive classes the student must attend to reach 75%;
     *         0 if already at or above 75%
     */
    public int getClassesNeededFor75() {
        return classesNeededFor75;
    }

    /** @return total planned classes per academic calendar; 0 if not set */
    public int getPlannedClasses() {
        return plannedClasses;
    }

    /**
     * @return future classes the student must attend (out of remaining planned) to hit 75%;
     *         0 if already on track or no calendar data
     */
    public int getClassesNeededInFuture() {
        return classesNeededInFuture;
    }

    @Override
    public String toString() {
        return "AttendanceReport{" +
                "studentId='" + studentId + '\'' +
                ", studentName='" + studentName + '\'' +
                ", courseId='" + courseId + '\'' +
                ", courseName='" + courseName + '\'' +
                ", totalClasses=" + totalClasses +
                ", classesAttended=" + classesAttended +
                ", percentage=" + percentage +
                ", lowAttendanceWarning=" + lowAttendanceWarning +
                ", plannedClasses=" + plannedClasses +
                ", classesNeededFor75=" + classesNeededFor75 +
                ", classesNeededInFuture=" + classesNeededInFuture +
                '}';
    }
}
