# Day 07 – Introduction to Microservices (Monolith Analysis)

## Monolithic Architecture Diagram
```mermaid
flowchart TB
    Client["Client / Browser / Postman"] --> App["Single Spring Boot Monolith (Port 8080)"]
    subgraph App
        SM["Student Module"]
        CM["Course Module"]
        MM["Marks Module"]
        DM["Department Module"]
    end
    SM --> DM
    CM --> DM
    MM --> SM
    MM --> CM
    App --> DB[("Single Shared Database")]
```

## Module Dependencies
- **Student Module** depends on **Department Module** (`departmentId`).
- **Course Module** depends on **Department Module** (`departmentId`).
- **Marks Module** depends on **Student Module** (`studentId`) and **Course Module** (`courseId`).
- All modules share the same JVM process, deployment artifact, and relational database.

## Monolithic vs Microservices Architecture
| Aspect | Monolithic | Microservices |
| --- | --- | --- |
| Deployment | Single JAR/WAR | Independent services deployed separately |
| Scaling | Scale entire app | Scale only bottleneck services |
| Database | Single shared schema | Database-per-service |
| Fault Isolation | One bug can crash entire app | Isolated failures with circuit breakers |
| Tech Stack | Single language/framework | Polyglot per service |
| Complexity | Simpler locally, harder as team grows | Requires Discovery, Gateway, Observability |
| Network Latency | In-process method calls | HTTP/Feign/Kafka communication |
