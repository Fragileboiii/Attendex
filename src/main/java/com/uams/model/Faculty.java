package com.uams.model;

/**
 * Represents a faculty member at the university.
 */
public class Faculty {

    /** Unique identifier for the faculty member. */
    private String facultyId;

    /** Full name of the faculty member. */
    private String name;

    /** Department the faculty member belongs to. */
    private String department;

    /**
     * Constructs a Faculty with all fields.
     *
     * @param facultyId  unique faculty identifier
     * @param name       full name of the faculty member
     * @param department department the faculty member belongs to
     */
    public Faculty(String facultyId, String name, String department) {
        this.facultyId = facultyId;
        this.name = name;
        this.department = department;
    }

    /** @return the faculty member's unique identifier */
    public String getFacultyId() {
        return facultyId;
    }

    /** @param facultyId the faculty member's unique identifier */
    public void setFacultyId(String facultyId) {
        this.facultyId = facultyId;
    }

    /** @return the faculty member's full name */
    public String getName() {
        return name;
    }

    /** @param name the faculty member's full name */
    public void setName(String name) {
        this.name = name;
    }

    /** @return the faculty member's department */
    public String getDepartment() {
        return department;
    }

    /** @param department the faculty member's department */
    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String toString() {
        return "Faculty{" +
                "facultyId='" + facultyId + '\'' +
                ", name='" + name + '\'' +
                ", department='" + department + '\'' +
                '}';
    }
}
