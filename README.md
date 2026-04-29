# University Attendance Management System (UAMS)

A modular, object-oriented Java application for managing student attendance across university departments and courses.

## Features

- **Role-based access**: Admin, Faculty, and Student roles with distinct permissions
- **Student Management**: Add, update, delete, and search students
- **Faculty Management**: Add and remove faculty, assign to courses
- **Course Management**: Create courses per department, assign faculty
- **Attendance Marking**: Faculty mark Present/Absent per student per session
- **Attendance Reports**: Student-wise and course-wise reports with low-attendance warnings (<75%)
- **CSV Export**: Export attendance reports to CSV files
- **Dual Storage**: MySQL via JDBC (primary) with automatic CSV fallback
- **Account Lockout**: Accounts locked after 3 consecutive failed login attempts

## Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.x (optional — falls back to CSV if unavailable)

## Setup

### 1. Database (optional)

If using MySQL, run the schema script:

```bash
mysql -u root -p < src/main/resources/schema.sql
```

Update `src/main/resources/db.properties` with your credentials:

```properties
db.url=jdbc:mysql://localhost:3306/uams
db.username=your_username
db.password=your_password
```

### 2. Build

```bash
mvn package -DskipTests
```

### 3. Run

```bash
# Without sample data
java -jar target/university-attendance-management-1.0.0.jar

# With sample data pre-loaded
java -jar target/university-attendance-management-1.0.0.jar --seed
```

If MySQL is unavailable, the application automatically falls back to CSV storage in a `data/` directory.

## Sample Credentials (after --seed)

| Username | Password     | Role    |
|----------|-------------|---------|
| admin    | admin123    | Admin   |
| alice    | faculty123  | Faculty |
| bob      | faculty123  | Faculty |
| charlie  | student123  | Student |
| diana    | student123  | Student |
| eve      | student123  | Student |

## Project Structure
+
```
src/main/java/com/uams/
├── Main.java                    # Bootstrap entry point
├── cli/                         # Menu-driven CLI layer
│   ├── LoginCLI.java
│   ├── AdminCLI.java
│   ├── FacultyCLI.java
│   ├── StudentCLI.java
│   └── MenuHelper.java
├── model/                       # Domain models
│   ├── Student.java
│   ├── Faculty.java
│   ├── Course.java
│   ├── AttendanceRecord.java
│   ├── AttendanceReport.java
│   ├── SessionContext.java
│   ├── UserCredential.java
│   └── enums/
│       ├── Role.java
│       └── AttendanceStatus.java
├── exception/                   # Typed exception hierarchy
│   ├── UAMSException.java
│   ├── AuthException.java
│   ├── ValidationException.java
│   └── StorageException.java
├── service/                     # Service interfaces
│   ├── AuthService.java
│   ├── StudentService.java
│   ├── FacultyService.java
│   ├── CourseService.java
│   ├── AttendanceService.java
│   └── impl/                    # Service implementations
│       ├── AuthServiceImpl.java
│       ├── StudentServiceImpl.java
│       ├── FacultyServiceImpl.java
│       ├── CourseServiceImpl.java
│       └── AttendanceServiceImpl.java
├── storage/                     # Storage layer
│   ├── StorageManager.java      # Interface
│   ├── jdbc/
│   │   └── JdbcStorageManager.java
│   ├── csv/
│   │   └── CsvStorageManager.java
│   └── memory/
│       └── InMemoryStorageManager.java  # For testing
└── seed/
    └── DataSeeder.java          # Sample data seeder

src/main/resources/
├── db.properties                # JDBC connection config
└── schema.sql                   # MySQL DDL
```

## Running Tests

```bash
mvn test
```

Tests use `InMemoryStorageManager` — no database or filesystem required.

## Architecture

The system follows a 3-layer MVC architecture:

```
CLI Layer (View/Controller)
    ↓
Service Layer (Business Logic)
    ↓
Storage Layer (Persistence)
```

- **CLI Layer**: `LoginCLI`, `AdminCLI`, `FacultyCLI`, `StudentCLI` — handle user interaction
- **Service Layer**: Business logic, role enforcement, validation
- **Storage Layer**: `StorageManager` interface with JDBC and CSV implementations
