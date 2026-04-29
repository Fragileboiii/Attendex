package com.uams.model;

/**
 * Represents the academic calendar entry for a course,
 * defining the total number of classes planned for the semester.
 */
public class AcademicCalendar {

    private final String courseId;
    private final String courseName;
    private final int totalPlannedClasses;

    public AcademicCalendar(String courseId, String courseName, int totalPlannedClasses) {
        this.courseId = courseId;
        this.courseName = courseName;
        this.totalPlannedClasses = totalPlannedClasses;
    }

    public String getCourseId() { return courseId; }
    public String getCourseName() { return courseName; }
    public int getTotalPlannedClasses() { return totalPlannedClasses; }

    @Override
    public String toString() {
        return courseId + " - " + courseName + " | Planned Classes: " + totalPlannedClasses;
    }
}
