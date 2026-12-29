package com.wipro.kafka;

import java.time.Instant;

public record StudentRegisteredEvent(
        Long studentId,
        String studentName,
        String email,
        String department,
        Instant registeredAt
) {}
