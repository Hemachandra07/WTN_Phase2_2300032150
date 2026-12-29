# Day 03 – Spring Data JPA Advanced Operations

## Exercises Covered
1. **Pagination & Sorting**: `GET /students?page=0&size=5&sortBy=marks&direction=desc` and department filter `GET /students/department/CSE`.
2. **Entity Relationships**:
   - `Student` ↔ `Address` (**One-to-One**)
   - `Department` ↔ `Students` (**One-to-Many**)
   - `Students` ↔ `Courses` (**Many-to-Many**)
3. **Custom JPQL Queries**:
   - `findTopPerformers(minMarks)`
   - `findStudentsByCourseTitle(courseTitle)`
   - `findAverageMarksByDepartment(dept)`

## Run
```bash
mvn test
mvn spring-boot:run
```
