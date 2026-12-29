package com.wipro.student.service;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

@Service
public class StudentCourseFacade {

    private final RestTemplate restTemplate;

    public StudentCourseFacade(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @CircuitBreaker(name = "courseService", fallbackMethod = "courseFallback")
    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> fetchCoursesForStudent(Long studentId) {
        return restTemplate.getForObject("http://localhost:8082/courses", List.class);
    }

    // Fallback executes when course-service fails or circuit is OPEN
    public List<Map<String, Object>> courseFallback(Long studentId, Throwable ex) {
        return List.of(Map.of(
                "code", "FALLBACK",
                "title", "Course Service temporarily unavailable (served by Resilience4J fallback)",
                "studentId", studentId,
                "reason", ex.getMessage() != null ? ex.getMessage() : "Service Down"
        ));
    }
}
