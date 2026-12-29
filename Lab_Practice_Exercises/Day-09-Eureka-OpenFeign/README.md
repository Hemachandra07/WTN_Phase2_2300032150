# Day 09 – Netflix OSS and Spring Cloud (Eureka & OpenFeign)

## Exercises Covered
1. Eureka Discovery Server (`eureka-server/` on port `8761`).
2. Eureka Client configuration for `student-service`, `course-service`, and `marks-service`:
```properties
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
eureka.instance.prefer-ip-address=true
```
3. Verify all registered services on `http://localhost:8761`.
4. Service-to-service communication using **OpenFeign** + **Spring Cloud LoadBalancer** (`openfeign-example/CourseFeignClient.java`).
