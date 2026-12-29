# Day 13 – GenAI and Backend Evaluation

## Exercise 1: GenAI-Generated REST API Test Cases
| ID | Endpoint | Input | Expected Status | Expected Behavior |
| --- | --- | --- | --- | --- |
| TC-01 | `POST /students` | Valid student JSON | `201 Created` | Returns created student with generated ID |
| TC-02 | `POST /students` | Blank name, invalid email, marks `150` | `400 Bad Request` | Field-level validation error map |
| TC-03 | `POST /students` | Duplicate email | `409 Conflict` | `DuplicateStudentException` message |
| TC-04 | `GET /students/{id}` | Existing ID | `200 OK` | Returns matching student |
| TC-05 | `GET /students/{id}` | Non-existent ID `999` | `404 Not Found` | `StudentNotFoundException` message |
| TC-06 | `PUT /students/{id}` | Valid update payload | `200 OK` | Persists updated fields |
| TC-07 | `DELETE /students/{id}` | Existing ID | `204 No Content` | Deletes student; subsequent GET returns `404` |

## Exercise 2: Spring Boot Exception Explanation & Debugging Steps
**Exception**: `org.springframework.dao.DataIntegrityViolationException: Duplicate entry 'aarav@wipro.edu' for key 'students.UK_email'`
- **Root Cause**: A `UNIQUE` constraint on the `email` column was violated during `INSERT` or `UPDATE`.
- **Debugging Steps**:
  1. Check the root cause line in the stack trace (`Caused by: SQLIntegrityConstraintViolationException`).
  2. Query the database: `SELECT * FROM students WHERE email = 'aarav@wipro.edu';`.
  3. Add a service-layer guard `if (repository.existsByEmail(email)) throw new DuplicateStudentException(...)`.
  4. Map `DuplicateStudentException` to HTTP `409 Conflict` in `@RestControllerAdvice`.

## Exercise 3: Verified SQL Queries
```sql
-- 1. All students ordered by marks descending
SELECT student_id, student_name, department, marks FROM students ORDER BY marks DESC;

-- 2. Average marks per department
SELECT department, ROUND(AVG(marks), 2) AS avg_marks, COUNT(*) AS total_students
FROM students
GROUP BY department;

-- 3. Top scorers above 85
SELECT * FROM students WHERE marks > 85;

-- 4. Students enrolled in a specific course (Many-to-Many join)
SELECT s.student_name, c.title
FROM students s
JOIN student_courses sc ON s.student_id = sc.student_id
JOIN courses c ON sc.course_id = c.id
WHERE c.title = 'Java Full Stack';
```

## Exercise 4: Code Review of `StudentService`
| Finding | Risk | Recommended Improvement |
| --- | --- | --- |
| Returning JPA entities directly from controllers | Over-exposing internal fields & lazy-loading errors | Use Request/Response DTOs (`StudentRequest`, `StudentResponse`) |
| Missing `@Transactional` on write operations | Partial state updates under errors | Annotate mutating methods with `@Transactional` |
| Generic `NoSuchElementException` | Ambiguous HTTP status handling | Use domain exceptions (`StudentNotFoundException`) + `@RestControllerAdvice` |
| No duplicate email check before `save()` | Leaks raw SQL constraint errors to clients | Check `existsByEmail()` and throw `DuplicateStudentException` |
| Direct field injection (`@Autowired` on fields) | Harder to unit test | Use constructor injection (immutable `final` fields) |

## Exercise 5: Backend Mini Project
See [Backend-Mini-Project](../Backend-Mini-Project/README.md). The `Capstone-Project/` folder is reserved for your separate capstone project.
