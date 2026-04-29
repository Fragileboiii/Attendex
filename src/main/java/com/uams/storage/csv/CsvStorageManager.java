package com.uams.storage.csv;

import com.opencsv.CSVReader;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvException;
import com.uams.exception.StorageException;
import com.uams.model.AcademicCalendar;
import com.uams.model.AttendanceRecord;
import com.uams.model.Course;
import com.uams.model.Faculty;
import com.uams.model.Student;
import com.uams.model.UserCredential;
import com.uams.model.enums.AttendanceStatus;
import com.uams.model.enums.Role;
import com.uams.storage.StorageManager;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * CSV-file-backed implementation of {@link StorageManager}.
 *
 * <p>Each entity type is persisted in its own CSV file within the configured data
 * directory. Files are read in full on every operation and overwritten completely on
 * every mutation — no in-memory cache is maintained, so the files are always the
 * authoritative source of truth.
 *
 * <p>CSV file layout:
 * <ul>
 *   <li>{@code students.csv}   — studentId, name, department, year, semester</li>
 *   <li>{@code faculty.csv}    — facultyId, name, department</li>
 *   <li>{@code courses.csv}    — courseId, courseName, department, facultyId</li>
 *   <li>{@code attendance.csv} — studentId, courseId, date (yyyy-MM-dd), status</li>
 *   <li>{@code users.csv}      — username, passwordHash, role, linkedId, failedAttempts, locked</li>
 * </ul>
 *
 * <p>All {@link IOException}s are caught and re-thrown as {@link StorageException}.
 */
public class CsvStorageManager implements StorageManager {

    private final Path dataDir;

    private static final String STUDENTS_FILE        = "students.csv";
    private static final String FACULTY_FILE         = "faculty.csv";
    private static final String COURSES_FILE         = "courses.csv";
    private static final String ATTENDANCE_FILE      = "attendance.csv";
    private static final String USERS_FILE           = "users.csv";
    private static final String CALENDAR_FILE        = "academic_calendar.csv";

    /**
     * Constructs a {@code CsvStorageManager} that reads and writes CSV files in the
     * given directory. The directory must already exist; it will not be created
     * automatically.
     *
     * @param dataDir path to the directory that contains (or will contain) the CSV files
     */
    public CsvStorageManager(Path dataDir) {
        this.dataDir = dataDir;
    }

    // =========================================================================
    // Private helpers — Students
    // =========================================================================

    private List<Student> readStudents() throws StorageException {
        Path file = dataDir.resolve(STUDENTS_FILE);
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try (CSVReader reader = new CSVReader(new FileReader(file.toFile()))) {
            List<String[]> rows = reader.readAll();
            List<Student> result = new ArrayList<>();
            for (String[] row : rows) {
                if (row.length < 5) continue;
                result.add(new Student(
                        row[0],
                        row[1],
                        row[2],
                        Integer.parseInt(row[3]),
                        Integer.parseInt(row[4])
                ));
            }
            return result;
        } catch (IOException | CsvException e) {
            throw new StorageException("Failed to read " + STUDENTS_FILE, e);
        }
    }

    private void writeStudents(List<Student> students) throws StorageException {
        Path file = dataDir.resolve(STUDENTS_FILE);
        try (CSVWriter writer = new CSVWriter(new FileWriter(file.toFile(), false))) {
            for (Student s : students) {
                writer.writeNext(new String[]{
                        s.getStudentId(),
                        s.getName(),
                        s.getDepartment(),
                        String.valueOf(s.getYear()),
                        String.valueOf(s.getSemester())
                });
            }
        } catch (IOException e) {
            throw new StorageException("Failed to write " + STUDENTS_FILE, e);
        }
    }

    // =========================================================================
    // Private helpers — Faculty
    // =========================================================================

    private List<Faculty> readFaculty() throws StorageException {
        Path file = dataDir.resolve(FACULTY_FILE);
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try (CSVReader reader = new CSVReader(new FileReader(file.toFile()))) {
            List<String[]> rows = reader.readAll();
            List<Faculty> result = new ArrayList<>();
            for (String[] row : rows) {
                if (row.length < 3) continue;
                result.add(new Faculty(row[0], row[1], row[2]));
            }
            return result;
        } catch (IOException | CsvException e) {
            throw new StorageException("Failed to read " + FACULTY_FILE, e);
        }
    }

    private void writeFaculty(List<Faculty> facultyList) throws StorageException {
        Path file = dataDir.resolve(FACULTY_FILE);
        try (CSVWriter writer = new CSVWriter(new FileWriter(file.toFile(), false))) {
            for (Faculty f : facultyList) {
                writer.writeNext(new String[]{
                        f.getFacultyId(),
                        f.getName(),
                        f.getDepartment()
                });
            }
        } catch (IOException e) {
            throw new StorageException("Failed to write " + FACULTY_FILE, e);
        }
    }

    // =========================================================================
    // Private helpers — Courses
    // =========================================================================

    private List<Course> readCourses() throws StorageException {
        Path file = dataDir.resolve(COURSES_FILE);
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try (CSVReader reader = new CSVReader(new FileReader(file.toFile()))) {
            List<String[]> rows = reader.readAll();
            List<Course> result = new ArrayList<>();
            for (String[] row : rows) {
                if (row.length < 4) continue;
                String facultyId = row[3].isEmpty() ? null : row[3];
                result.add(new Course(row[0], row[1], row[2], facultyId));
            }
            return result;
        } catch (IOException | CsvException e) {
            throw new StorageException("Failed to read " + COURSES_FILE, e);
        }
    }

    private void writeCourses(List<Course> courses) throws StorageException {
        Path file = dataDir.resolve(COURSES_FILE);
        try (CSVWriter writer = new CSVWriter(new FileWriter(file.toFile(), false))) {
            for (Course c : courses) {
                writer.writeNext(new String[]{
                        c.getCourseId(),
                        c.getCourseName(),
                        c.getDepartment(),
                        c.getFacultyId() == null ? "" : c.getFacultyId()
                });
            }
        } catch (IOException e) {
            throw new StorageException("Failed to write " + COURSES_FILE, e);
        }
    }

    // =========================================================================
    // Private helpers — Attendance
    // =========================================================================

    private List<AttendanceRecord> readAttendance() throws StorageException {
        Path file = dataDir.resolve(ATTENDANCE_FILE);
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try (CSVReader reader = new CSVReader(new FileReader(file.toFile()))) {
            List<String[]> rows = reader.readAll();
            List<AttendanceRecord> result = new ArrayList<>();
            for (String[] row : rows) {
                if (row.length < 4) continue;
                result.add(new AttendanceRecord(
                        row[0],
                        row[1],
                        LocalDate.parse(row[2]),
                        AttendanceStatus.valueOf(row[3])
                ));
            }
            return result;
        } catch (IOException | CsvException e) {
            throw new StorageException("Failed to read " + ATTENDANCE_FILE, e);
        }
    }

    private void writeAttendance(List<AttendanceRecord> records) throws StorageException {
        Path file = dataDir.resolve(ATTENDANCE_FILE);
        try (CSVWriter writer = new CSVWriter(new FileWriter(file.toFile(), false))) {
            for (AttendanceRecord r : records) {
                writer.writeNext(new String[]{
                        r.getStudentId(),
                        r.getCourseId(),
                        r.getDate().toString(),
                        r.getStatus().name()
                });
            }
        } catch (IOException e) {
            throw new StorageException("Failed to write " + ATTENDANCE_FILE, e);
        }
    }

    // =========================================================================
    // Private helpers — Credentials
    // =========================================================================

    private List<UserCredential> readCredentials() throws StorageException {
        Path file = dataDir.resolve(USERS_FILE);
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try (CSVReader reader = new CSVReader(new FileReader(file.toFile()))) {
            List<String[]> rows = reader.readAll();
            List<UserCredential> result = new ArrayList<>();
            for (String[] row : rows) {
                if (row.length < 6) continue;
                result.add(new UserCredential(
                        row[0],
                        row[1],
                        Role.valueOf(row[2]),
                        row[3],
                        Integer.parseInt(row[4]),
                        Boolean.parseBoolean(row[5])
                ));
            }
            return result;
        } catch (IOException | CsvException e) {
            throw new StorageException("Failed to read " + USERS_FILE, e);
        }
    }

    private void writeCredentials(List<UserCredential> credentials) throws StorageException {
        Path file = dataDir.resolve(USERS_FILE);
        try (CSVWriter writer = new CSVWriter(new FileWriter(file.toFile(), false))) {
            for (UserCredential c : credentials) {
                writer.writeNext(new String[]{
                        c.getUsername(),
                        c.getPasswordHash(),
                        c.getRole().name(),
                        c.getLinkedId(),
                        String.valueOf(c.getFailedAttempts()),
                        String.valueOf(c.isLocked())
                });
            }
        } catch (IOException e) {
            throw new StorageException("Failed to write " + USERS_FILE, e);
        }
    }

    // =========================================================================
    // StorageManager — Students
    // =========================================================================

    @Override
    public void saveStudent(Student s) throws StorageException {
        List<Student> all = readStudents();
        all.add(s);
        writeStudents(all);
    }

    @Override
    public void updateStudent(Student s) throws StorageException {
        List<Student> all = readStudents();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getStudentId().equals(s.getStudentId())) {
                all.set(i, s);
                writeStudents(all);
                return;
            }
        }
        writeStudents(all);
    }

    @Override
    public void deleteStudent(String studentId) throws StorageException {
        List<Student> all = readStudents();
        all.removeIf(s -> s.getStudentId().equals(studentId));
        writeStudents(all);
        deleteAttendanceByStudent(studentId);
    }

    @Override
    public Optional<Student> findStudent(String studentId) throws StorageException {
        return readStudents().stream()
                .filter(s -> s.getStudentId().equals(studentId))
                .findFirst();
    }

    @Override
    public List<Student> findStudentsByNameOrDept(String query) throws StorageException {
        if (query == null) {
            return new ArrayList<>();
        }
        String lower = query.toLowerCase();
        return readStudents().stream()
                .filter(s -> (s.getName() != null && s.getName().toLowerCase().contains(lower))
                        || (s.getDepartment() != null && s.getDepartment().toLowerCase().contains(lower)))
                .collect(Collectors.toList());
    }

    // =========================================================================
    // StorageManager — Faculty
    // =========================================================================

    @Override
    public void saveFaculty(Faculty f) throws StorageException {
        List<Faculty> all = readFaculty();
        all.add(f);
        writeFaculty(all);
    }

    @Override
    public void deleteFaculty(String facultyId) throws StorageException {
        List<Faculty> all = readFaculty();
        all.removeIf(f -> f.getFacultyId().equals(facultyId));
        writeFaculty(all);
        // Unassign from courses
        List<Course> courses = readCourses();
        boolean changed = false;
        for (Course c : courses) {
            if (facultyId.equals(c.getFacultyId())) {
                c.setFacultyId(null);
                changed = true;
            }
        }
        if (changed) {
            writeCourses(courses);
        }
    }

    @Override
    public Optional<Faculty> findFaculty(String facultyId) throws StorageException {
        return readFaculty().stream()
                .filter(f -> f.getFacultyId().equals(facultyId))
                .findFirst();
    }

    // =========================================================================
    // StorageManager — Courses
    // =========================================================================

    @Override
    public void saveCourse(Course c) throws StorageException {
        List<Course> all = readCourses();
        all.add(c);
        writeCourses(all);
    }

    @Override
    public void updateCourse(Course c) throws StorageException {
        List<Course> all = readCourses();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getCourseId().equals(c.getCourseId())) {
                all.set(i, c);
                writeCourses(all);
                return;
            }
        }
        writeCourses(all);
    }

    @Override
    public void deleteCourse(String courseId) throws StorageException {
        List<Course> all = readCourses();
        all.removeIf(c -> c.getCourseId().equals(courseId));
        writeCourses(all);
        deleteAttendanceByCourse(courseId);
    }

    @Override
    public Optional<Course> findCourse(String courseId) throws StorageException {
        return readCourses().stream()
                .filter(c -> c.getCourseId().equals(courseId))
                .findFirst();
    }

    @Override
    public List<Course> findCoursesByDepartment(String dept) throws StorageException {
        if (dept == null) {
            return new ArrayList<>();
        }
        return readCourses().stream()
                .filter(c -> dept.equals(c.getDepartment()))
                .collect(Collectors.toList());
    }

    // =========================================================================
    // StorageManager — Attendance
    // =========================================================================

    @Override
    public void saveOrUpdateAttendance(AttendanceRecord r) throws StorageException {
        List<AttendanceRecord> all = readAttendance();
        for (int i = 0; i < all.size(); i++) {
            AttendanceRecord existing = all.get(i);
            if (existing.getStudentId().equals(r.getStudentId())
                    && existing.getCourseId().equals(r.getCourseId())
                    && existing.getDate().equals(r.getDate())) {
                all.set(i, r);
                writeAttendance(all);
                return;
            }
        }
        all.add(r);
        writeAttendance(all);
    }

    @Override
    public List<AttendanceRecord> findAttendance(String courseId, LocalDate date) throws StorageException {
        return readAttendance().stream()
                .filter(r -> r.getCourseId().equals(courseId) && r.getDate().equals(date))
                .collect(Collectors.toList());
    }

    @Override
    public List<AttendanceRecord> findAttendanceByStudent(String studentId) throws StorageException {
        return readAttendance().stream()
                .filter(r -> r.getStudentId().equals(studentId))
                .collect(Collectors.toList());
    }

    @Override
    public List<AttendanceRecord> findAttendanceByCourse(String courseId) throws StorageException {
        return readAttendance().stream()
                .filter(r -> r.getCourseId().equals(courseId))
                .collect(Collectors.toList());
    }

    @Override
    public void deleteAttendanceByStudent(String studentId) throws StorageException {
        List<AttendanceRecord> all = readAttendance();
        all.removeIf(r -> r.getStudentId().equals(studentId));
        writeAttendance(all);
    }

    @Override
    public void deleteAttendanceByCourse(String courseId) throws StorageException {
        List<AttendanceRecord> all = readAttendance();
        all.removeIf(r -> r.getCourseId().equals(courseId));
        writeAttendance(all);
    }

    // =========================================================================
    // StorageManager — Users
    // =========================================================================

    @Override
    public void saveCredential(UserCredential cred) throws StorageException {
        List<UserCredential> all = readCredentials();
        all.add(cred);
        writeCredentials(all);
    }

    @Override
    public Optional<UserCredential> findCredential(String username) throws StorageException {
        return readCredentials().stream()
                .filter(c -> c.getUsername().equals(username))
                .findFirst();
    }

    @Override
    public void incrementFailedAttempts(String username) throws StorageException {
        List<UserCredential> all = readCredentials();
        for (UserCredential c : all) {
            if (c.getUsername().equals(username)) {
                c.setFailedAttempts(c.getFailedAttempts() + 1);
                break;
            }
        }
        writeCredentials(all);
    }

    @Override
    public void lockAccount(String username) throws StorageException {
        List<UserCredential> all = readCredentials();
        for (UserCredential c : all) {
            if (c.getUsername().equals(username)) {
                c.setLocked(true);
                break;
            }
        }
        writeCredentials(all);
    }

    @Override
    public void resetFailedAttempts(String username) throws StorageException {
        List<UserCredential> all = readCredentials();
        for (UserCredential c : all) {
            if (c.getUsername().equals(username)) {
                c.setFailedAttempts(0);
                break;
            }
        }
        writeCredentials(all);
    }

    // =========================================================================
    // StorageManager — Academic Calendar
    // =========================================================================

    private List<AcademicCalendar> readCalendar() throws StorageException {
        Path file = dataDir.resolve(CALENDAR_FILE);
        if (!Files.exists(file)) return new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(file.toFile()))) {
            List<AcademicCalendar> result = new ArrayList<>();
            for (String[] row : reader.readAll()) {
                if (row.length < 3) continue;
                result.add(new AcademicCalendar(row[0], row[1], Integer.parseInt(row[2])));
            }
            return result;
        } catch (IOException | CsvException e) {
            throw new StorageException("Failed to read " + CALENDAR_FILE, e);
        }
    }

    private void writeCalendar(List<AcademicCalendar> entries) throws StorageException {
        Path file = dataDir.resolve(CALENDAR_FILE);
        try (CSVWriter writer = new CSVWriter(new FileWriter(file.toFile(), false))) {
            for (AcademicCalendar e : entries) {
                writer.writeNext(new String[]{e.getCourseId(), e.getCourseName(),
                        String.valueOf(e.getTotalPlannedClasses())});
            }
        } catch (IOException e) {
            throw new StorageException("Failed to write " + CALENDAR_FILE, e);
        }
    }

    @Override
    public List<AcademicCalendar> findAllCalendarEntries() throws StorageException {
        return readCalendar();
    }

    @Override
    public Optional<AcademicCalendar> findCalendarEntry(String courseId) throws StorageException {
        return readCalendar().stream()
                .filter(e -> e.getCourseId().equals(courseId))
                .findFirst();
    }

    @Override
    public void saveOrUpdateCalendarEntry(AcademicCalendar entry) throws StorageException {
        List<AcademicCalendar> all = readCalendar();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getCourseId().equals(entry.getCourseId())) {
                all.set(i, entry);
                writeCalendar(all);
                return;
            }
        }
        all.add(entry);
        writeCalendar(all);
    }
}
