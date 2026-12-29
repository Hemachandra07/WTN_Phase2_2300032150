# Day 08 – Convert Monolith into Microservices

Three independent Spring Boot services, each with its own port, controller, service layer, and database schema:

| Service | Port | Database | Base Path |
| --- | --- | --- | --- |
| `student-service` | `8081` | `student_db` | `/students` |
| `course-service` | `8082` | `course_db` | `/courses` |
| `marks-service` | `8083` | `marks_db` | `/marks` |

## Run Independently
```bash
cd student-service && mvn spring-boot:run
cd course-service && mvn spring-boot:run
cd marks-service && mvn spring-boot:run
```
