package com.uams.storage.jdbc;

import com.uams.exception.StorageException;
import com.uams.model.AttendanceRecord;
import com.uams.model.Course;
import com.uams.model.Faculty;
import com.uams.model.Student;
import com.uams.model.UserCredential;
import com.uams.model.enums.AttendanceStatus;
import com.uams.model.enums.Role;
import com.uams.storage.StorageManager;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

/**
 * JDBC-backed implementation of {@link StorageManager} that persists all data to a MySQL database.
 *
 * <p>Connection parameters are loaded from {@code db.properties} on the classpath. The file must
 * contain the keys {@code db.url}, {@code db.username}, and {@code db.password}.
 *
 * <p>All {@link SQLException}s are caught and re-thrown as {@link StorageException} so that
 * callers are insulated from JDBC implementation details.
 */
public class JdbcStorageManager implements StorageManager {

    private final Connection connection;

    /**
     * Constructs a {@code JdbcStorageManager} by loading {@code db.properties} from the classpath
     * and opening a JDBC connection to the configured MySQL database.
     *
     * @throws SQLException if the connection cannot be established or {@code db.properties} is missing
     */
    public JdbcStorageManager() throws SQLException {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (is == null) {
                throw new SQLException("db.properties not found on classpath");
            }
            props.load(is);
        } catch (IOException e) {
            throw new SQLException("Failed to load db.properties", e);
        }

        String url = props.getProperty("db.url");
        String username = props.getProperty("db.username");
        String password = props.getProperty("db.password");

        this.connection = DriverManager.getConnection(url, username, password);
    }

    // -------------------------------------------------------------------------
    // Students
    // -------------------------------------------------------------------------

    @Override
    public void saveStudent(Student s) throws StorageException {
        String sql = "INSERT INTO students (student_id, name, department, year, semester) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, s.getStudentId());
            ps.setString(2, s.getName());
            ps.setString(3, s.getDepartment());
            ps.setInt(4, s.getYear());
            ps.setInt(5, s.getSemester());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to save student: " + s.getStudentId(), e);
        }
    }

    @Override
    public void updateStudent(Student s) throws StorageException {
        String sql = "UPDATE students SET name=?, department=?, year=?, semester=? WHERE student_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getDepartment());
            ps.setInt(3, s.getYear());
            ps.setInt(4, s.getSemester());
            ps.setString(5, s.getStudentId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to update student: " + s.getStudentId(), e);
        }
    }

    @Override
    public void deleteStudent(String studentId) throws StorageException {
        deleteAttendanceByStudent(studentId);
        String sql = "DELETE FROM students WHERE student_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to delete student: " + studentId, e);
        }
    }

    @Override
    public Optional<Student> findStudent(String studentId) throws StorageException {
        String sql = "SELECT * FROM students WHERE student_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapStudent(rs));
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Failed to find student: " + studentId, e);
        }
        return Optional.empty();
    }

    @Override
    public List<Student> findStudentsByNameOrDept(String query) throws StorageException {
        String sql = "SELECT * FROM students WHERE LOWER(name) LIKE ? OR LOWER(department) LIKE ?";
        String pattern = "%" + query.toLowerCase() + "%";
        List<Student> results = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapStudent(rs));
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Failed to search students by name or department", e);
        }
        return results;
    }

    private Student mapStudent(ResultSet rs) throws SQLException {
        return new Student(
                rs.getString("student_id"),
                rs.getString("name"),
                rs.getString("department"),
                rs.getInt("year"),
                rs.getInt("semester")
        );
    }

    // -------------------------------------------------------------------------
    // Faculty
    // -------------------------------------------------------------------------

    @Override
    public void saveFaculty(Faculty f) throws StorageException {
        String sql = "INSERT INTO faculty (faculty_id, name, department) VALUES (?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, f.getFacultyId());
            ps.setString(2, f.getName());
            ps.setString(3, f.getDepartment());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to save faculty: " + f.getFacultyId(), e);
        }
    }

    @Override
    public void deleteFaculty(String facultyId) throws StorageException {
        String unassignSql = "UPDATE courses SET faculty_id=NULL WHERE faculty_id=?";
        try (PreparedStatement ps = connection.prepareStatement(unassignSql)) {
            ps.setString(1, facultyId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to unassign courses for faculty: " + facultyId, e);
        }

        String deleteSql = "DELETE FROM faculty WHERE faculty_id=?";
        try (PreparedStatement ps = connection.prepareStatement(deleteSql)) {
            ps.setString(1, facultyId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to delete faculty: " + facultyId, e);
        }
    }

    @Override
    public Optional<Faculty> findFaculty(String facultyId) throws StorageException {
        String sql = "SELECT * FROM faculty WHERE faculty_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, facultyId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapFaculty(rs));
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Failed to find faculty: " + facultyId, e);
        }
        return Optional.empty();
    }

    private Faculty mapFaculty(ResultSet rs) throws SQLException {
        return new Faculty(
                rs.getString("faculty_id"),
                rs.getString("name"),
                rs.getString("department")
        );
    }

    // -------------------------------------------------------------------------
    // Courses
    // -------------------------------------------------------------------------

    @Override
    public void saveCourse(Course c) throws StorageException {
        String sql = "INSERT INTO courses (course_id, course_name, department, faculty_id) VALUES (?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, c.getCourseId());
            ps.setString(2, c.getCourseName());
            ps.setString(3, c.getDepartment());
            if (c.getFacultyId() != null) {
                ps.setString(4, c.getFacultyId());
            } else {
                ps.setNull(4, java.sql.Types.VARCHAR);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to save course: " + c.getCourseId(), e);
        }
    }

    @Override
    public void updateCourse(Course c) throws StorageException {
        String sql = "UPDATE courses SET course_name=?, department=?, faculty_id=? WHERE course_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, c.getCourseName());
            ps.setString(2, c.getDepartment());
            if (c.getFacultyId() != null) {
                ps.setString(3, c.getFacultyId());
            } else {
                ps.setNull(3, java.sql.Types.VARCHAR);
            }
            ps.setString(4, c.getCourseId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to update course: " + c.getCourseId(), e);
        }
    }

    @Override
    public void deleteCourse(String courseId) throws StorageException {
        deleteAttendanceByCourse(courseId);
        String sql = "DELETE FROM courses WHERE course_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, courseId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to delete course: " + courseId, e);
        }
    }

    @Override
    public Optional<Course> findCourse(String courseId) throws StorageException {
        String sql = "SELECT * FROM courses WHERE course_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapCourse(rs));
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Failed to find course: " + courseId, e);
        }
        return Optional.empty();
    }

    @Override
    public List<Course> findCoursesByDepartment(String dept) throws StorageException {
        String sql = "SELECT * FROM courses WHERE department=?";
        List<Course> results = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, dept);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapCourse(rs));
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Failed to find courses by department: " + dept, e);
        }
        return results;
    }

    private Course mapCourse(ResultSet rs) throws SQLException {
        String facultyId = rs.getString("faculty_id");
        return new Course(
                rs.getString("course_id"),
                rs.getString("course_name"),
                rs.getString("department"),
                facultyId
        );
    }

    // -------------------------------------------------------------------------
    // Attendance
    // -------------------------------------------------------------------------

    @Override
    public void saveOrUpdateAttendance(AttendanceRecord r) throws StorageException {
        String sql = "INSERT INTO attendance (student_id, course_id, date, status) VALUES (?,?,?,?) " +
                     "ON DUPLICATE KEY UPDATE status=VALUES(status)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, r.getStudentId());
            ps.setString(2, r.getCourseId());
            ps.setDate(3, Date.valueOf(r.getDate()));
            ps.setString(4, r.getStatus().name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to save/update attendance record", e);
        }
    }

    @Override
    public List<AttendanceRecord> findAttendance(String courseId, LocalDate date) throws StorageException {
        String sql = "SELECT * FROM attendance WHERE course_id=? AND date=?";
        List<AttendanceRecord> results = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, courseId);
            ps.setDate(2, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapAttendanceRecord(rs));
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Failed to find attendance for course: " + courseId, e);
        }
        return results;
    }

    @Override
    public List<AttendanceRecord> findAttendanceByStudent(String studentId) throws StorageException {
        String sql = "SELECT * FROM attendance WHERE student_id=?";
        List<AttendanceRecord> results = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapAttendanceRecord(rs));
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Failed to find attendance for student: " + studentId, e);
        }
        return results;
    }

    @Override
    public List<AttendanceRecord> findAttendanceByCourse(String courseId) throws StorageException {
        String sql = "SELECT * FROM attendance WHERE course_id=?";
        List<AttendanceRecord> results = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, courseId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapAttendanceRecord(rs));
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Failed to find attendance for course: " + courseId, e);
        }
        return results;
    }

    @Override
    public void deleteAttendanceByStudent(String studentId) throws StorageException {
        String sql = "DELETE FROM attendance WHERE student_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to delete attendance for student: " + studentId, e);
        }
    }

    @Override
    public void deleteAttendanceByCourse(String courseId) throws StorageException {
        String sql = "DELETE FROM attendance WHERE course_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, courseId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to delete attendance for course: " + courseId, e);
        }
    }

    private AttendanceRecord mapAttendanceRecord(ResultSet rs) throws SQLException {
        return new AttendanceRecord(
                rs.getString("student_id"),
                rs.getString("course_id"),
                rs.getDate("date").toLocalDate(),
                AttendanceStatus.valueOf(rs.getString("status"))
        );
    }

    // -------------------------------------------------------------------------
    // Users
    // -------------------------------------------------------------------------

    @Override
    public void saveCredential(UserCredential cred) throws StorageException {
        String sql = "INSERT INTO users (username, password_hash, role, linked_id, failed_attempts, locked) VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, cred.getUsername());
            ps.setString(2, cred.getPasswordHash());
            ps.setString(3, cred.getRole().name());
            ps.setString(4, cred.getLinkedId());
            ps.setInt(5, cred.getFailedAttempts());
            ps.setBoolean(6, cred.isLocked());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to save credential for user: " + cred.getUsername(), e);
        }
    }

    @Override
    public Optional<UserCredential> findCredential(String username) throws StorageException {
        String sql = "SELECT * FROM users WHERE username=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapUserCredential(rs));
                }
            }
        } catch (SQLException e) {
            throw new StorageException("Failed to find credential for user: " + username, e);
        }
        return Optional.empty();
    }

    @Override
    public void incrementFailedAttempts(String username) throws StorageException {
        String sql = "UPDATE users SET failed_attempts = failed_attempts + 1 WHERE username=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to increment failed attempts for user: " + username, e);
        }
    }

    @Override
    public void lockAccount(String username) throws StorageException {
        String sql = "UPDATE users SET locked=TRUE WHERE username=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to lock account for user: " + username, e);
        }
    }

    @Override
    public void resetFailedAttempts(String username) throws StorageException {
        String sql = "UPDATE users SET failed_attempts=0 WHERE username=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new StorageException("Failed to reset failed attempts for user: " + username, e);
        }
    }

    private UserCredential mapUserCredential(ResultSet rs) throws SQLException {
        return new UserCredential(
                rs.getString("username"),
                rs.getString("password_hash"),
                Role.valueOf(rs.getString("role")),
                rs.getString("linked_id"),
                rs.getInt("failed_attempts"),
                rs.getBoolean("locked")
        );
    }

    // =========================================================================
    // StorageManager — Academic Calendar (stubs; CSV fallback handles this)
    // =========================================================================

    @Override
    public List<com.uams.model.AcademicCalendar> findAllCalendarEntries() throws StorageException {
        return new java.util.ArrayList<>();
    }

    @Override
    public Optional<com.uams.model.AcademicCalendar> findCalendarEntry(String courseId) throws StorageException {
        return Optional.empty();
    }

    @Override
    public void saveOrUpdateCalendarEntry(com.uams.model.AcademicCalendar entry) throws StorageException {
        // Not implemented for JDBC; use CSV fallback
    }
}
