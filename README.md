# Student Management REST API

A beginner-friendly Spring Boot 3 REST API using `JdbcTemplate` and MySQL.

## Prerequisites

- **Java 21**
- **Maven 3.8+**
- **MySQL** (e.g., XAMPP MySQL or standalone MySQL on `localhost:3306`)

## 1. Database Setup

Run `schema.sql` in phpMyAdmin or the MySQL CLI to create the `student_db` database and `students` table:

```bash
mysql -u root < schema.sql
```

Default connection settings live in `.env` (loaded automatically by `src/main/resources/application.properties` and ignored by git).

Copy `.env.example` to `.env` and set your MySQL credentials if needed:

```bash
cp .env.example .env
```

Then update `DB_USERNAME` and `DB_PASSWORD` in `.env`.

## 2. Run the Application

```bash
mvn spring-boot:run
```

Or build an executable JAR and run it:

```bash
mvn package
java -jar target/student-api-1.0.0.jar
```

The app starts on `http://localhost:8080`.

Open `http://localhost:8080/` in your browser to use the built-in Student Management web UI (view, search, add, edit, and delete students).

## 3. Run Tests

```bash
mvn test
```

## 4. API Endpoints

| Method | Endpoint | Description | Success Status |
|---|---|---|---|
| `POST` | `/api/students` | Create a new student | `201 Created` |
| `GET` | `/api/students` | Get all students | `200 OK` |
| `GET` | `/api/students/{id}` | Get a student by ID | `200 OK` |
| `PUT` | `/api/students/{id}` | Update a student by ID | `200 OK` |
| `DELETE` | `/api/students/{id}` | Delete a student by ID | `204 No Content` |

### Examples (`curl`)

Create a student:
```bash
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice Smith","email":"alice@example.com","course":"Computer Science"}'
```

Get all students:
```bash
curl http://localhost:8080/api/students
```

Get one student:
```bash
curl http://localhost:8080/api/students/1
```

Update a student:
```bash
curl -X PUT http://localhost:8080/api/students/1 \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice Smith","email":"alice@example.com","course":"Data Science"}'
```

Delete a student:
```bash
curl -X DELETE http://localhost:8080/api/students/1
```


## Academic Performance Modules

The application also includes an academic dashboard for registered students:

- **Subject marks:** Record one subject result per student. The backend validates the marks and calculates percentage and grade automatically.
- **Grade scale:** A+ (90–100), A (80–89.99), B (70–79.99), C (60–69.99), D (50–59.99), F (below 50).
- **Attendance:** Record PRESENT, ABSENT or LATE for a student on a date. Duplicate entries for the same student and date are prevented.
- **Dashboard summary:** Shows student count, marks entries, average recorded percentage and present-attendance rate.

### Additional database tables

Run the updated `schema.sql` in MySQL Workbench after selecting the `student_db` database. It creates:

- `subject_marks`: subject, maximum marks, marks obtained, calculated percentage and grade.
- `attendance_records`: student, date and attendance status.

Both tables reference `students(id)`; deleting a student also removes their related academic records.

### Academic API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/academics/summary` | Dashboard statistics |
| GET | `/api/academics/marks` | All subject marks |
| GET | `/api/academics/students/{studentId}/marks` | Marks for one student |
| POST | `/api/academics/marks` | Record subject marks |
| GET | `/api/academics/attendance` | Attendance register |
| POST | `/api/academics/attendance` | Record attendance |

Example marks request:

```json
{
  "studentId": 1,
  "subject": "Java Programming",
  "maxMarks": 100,
  "marksObtained": 85
}
```

The API calculates the percentage and grade on the server; clients should not supply those values.
