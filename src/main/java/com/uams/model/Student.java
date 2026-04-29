package com.uams.model;

/**
 * Represents a student enrolled in the university.
 */
public class Student {

    /** Unique identifier for the student. */
    private String studentId;

    /** Full name of the student. */
    private String name;

    /** Department the student belongs to. */
    private String department;

    /** Academic year of the student (e.g., 1, 2, 3, 4). */
    private int year;

    /** Current semester of the student. */
    private int semester;

    /**
     * Constructs a Student with all fields.
     *
     * @param studentId  unique student identifier
     * @param name       full name of the student
     * @param department department the student belongs to
     * @param year       academic year
     * @param semester   current semester
     */
    public Student(String studentId, String name, String department, int year, int semester) {
        this.studentId = studentId;
        this.name = name;
        this.department = department;
        this.year = year;
        this.semester = semester;
    }

    /** @return the student's unique identifier */
    public String getStudentId() {
        return studentId;
    }

    /** @param studentId the student's unique identifier */
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    /** @return the student's full name */
    public String getName() {
        return name;
    }

    /** @param name the student's full name */
    public void setName(String name) {
        this.name = name;
    }

    /** @return the student's department */
    public String getDepartment() {
        return department;
    }

    /** @param department the student's department */
    public void setDepartment(String department) {
        this.department = department;
    }

    /** @return the student's academic year */
    public int getYear() {
        return year;
    }

    /** @param year the student's academic year */
    public void setYear(int year) {
        this.year = year;
    }

    /** @return the student's current semester */
    public int getSemester() {
        return semester;
    }

    /** @param semester the student's current semester */
    public void setSemester(int semester) {
        this.semester = semester;
    }

    @Override
    public String toString() {
        return "Student{" +
                "studentId='" + studentId + '\'' +
                ", name='" + name + '\'' +
                ", department='" + department + '\'' +
                ", year=" + year +
                ", semester=" + semester +
                '}';
    }
}
