# Day 10 – Spring Cloud Gateway

## Configured Routes
- `/api/students/**` → `lb://STUDENT-SERVICE`
- `/api/courses/**` → `lb://COURSE-SERVICE`
- `/api/marks/**` → `lb://MARKS-SERVICE`

## Direct Service Access vs Gateway Access
| Aspect | Direct Access (`:8081/:8082/:8083`) | API Gateway (`:8080/api/**`) |
| --- | --- | --- |
| Entry Point | Multiple ports exposed to clients | Single unified entry point |
| Load Balancing | Client must track instances | Automatic via `lb://` + Eureka |
| Cross-Cutting Concerns | Duplicated per service | Centralized CORS, auth, rate limiting, logging |
| Security | Larger attack surface | Internal services stay behind gateway |
