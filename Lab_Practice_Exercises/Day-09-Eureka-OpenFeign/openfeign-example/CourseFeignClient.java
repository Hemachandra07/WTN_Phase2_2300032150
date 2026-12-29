package com.wipro.student.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;
import java.util.Map;

// Uses Eureka service discovery + Spring Cloud LoadBalancer automatically
@FeignClient(name = "course-service")
public interface CourseFeignClient {
    @GetMapping("/courses")
    List<Map<String, Object>> getAllCourses();

    @GetMapping("/courses/{id}")
    Map<String, Object> getCourseById(@PathVariable("id") Long id);
}
