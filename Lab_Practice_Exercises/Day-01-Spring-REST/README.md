# Day 01 – Spring REST API Fundamentals

## Exercises Covered
1. Spring Boot Student Management app with `Student` (`studentId`, `studentName`, `department`, `email`, `marks`) and `StudentController`.
2. REST endpoints:
   - `GET /students`
   - `GET /students/{id}`
   - `POST /students`
   - `PUT /students/{id}`
   - `DELETE /students/{id}`

## Run & Test
```bash
mvn test
mvn spring-boot:run
```

## Sample Postman Requests
- **POST** `http://localhost:8080/students`
```json
{
  "studentName": "Sneha Rao",
  "department": "CSE",
  "email": "sneha.rao@wipro.edu",
  "marks": 91.5
}
```
- **GET** `http://localhost:8080/students`
- **GET** `http://localhost:8080/students/1`
- **PUT** `http://localhost:8080/students/1`
- **DELETE** `http://localhost:8080/students/1`
