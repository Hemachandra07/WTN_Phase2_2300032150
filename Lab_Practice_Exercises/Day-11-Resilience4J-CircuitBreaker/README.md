# Day 11 – Circuit Breaker using Resilience4J

## State Machine Observed
```mermaid
stateDiagram-v2
    [*] --> CLOSED
    CLOSED --> OPEN: failureRate >= 50% (over 3+ calls)
    OPEN --> HALF_OPEN: waitDurationInOpenState = 10s
    HALF_OPEN --> CLOSED: 2 probe calls succeed
    HALF_OPEN --> OPEN: probe call fails
```

## Verification Steps
1. Start `student-service` and `course-service` → `/actuator/health` shows `courseService: CLOSED`.
2. Stop `course-service` and call the endpoint 3+ times → fallback response returned, state transitions to `OPEN`.
3. Wait 10 seconds → state transitions to `HALF_OPEN`.
4. Restart `course-service` and send 2 successful requests → state returns to `CLOSED`.
