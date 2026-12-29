# Day 02 – Spring Data JPA and Database Connectivity

## Exercises Covered
1. MySQL `studentdb` configuration in `application-mysql.properties` (plus zero-setup H2 default in `application.properties`).
2. `Student` JPA entity and `StudentRepository` extending `JpaRepository<Student, Long>`.
3. Custom finder methods:
   - `findByDepartment(String department)`
   - `findByStudentName(String studentName)`
   - `findByMarksGreaterThan(Double marks)`
4. SQL verification script: `verify-mysql.sql`.

## Run
```bash
mvn test
# With MySQL:
mvn spring-boot:run -Dspring-boot.run.profiles=mysql
# With H2 in-memory:
mvn spring-boot:run
```
