package com.wipro.course;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@SpringBootApplication
public class CourseServiceApplication {
    public static void main(String[] args) { SpringApplication.run(CourseServiceApplication.class, args); }
}

@Entity @Table(name = "courses")
class Course {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    private String title;
    private Integer credits;

    public Course() {}
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getCode() { return code; } public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public Integer getCredits() { return credits; } public void setCredits(Integer credits) { this.credits = credits; }
}

interface CourseRepository extends JpaRepository<Course, Long> {}

@Service
class CourseService {
    private final CourseRepository repo;
    CourseService(CourseRepository repo) { this.repo = repo; }
    List<Course> getAll() { return repo.findAll(); }
    Course getById(Long id) { return repo.findById(id).orElseThrow(); }
    Course save(Course c) { return repo.save(c); }
    void delete(Long id) { repo.deleteById(id); }
}

@RestController @RequestMapping("/courses")
class CourseController {
    private final CourseService service;
    CourseController(CourseService service) { this.service = service; }
    @GetMapping public List<Course> all() { return service.getAll(); }
    @GetMapping("/{id}") public Course one(@PathVariable Long id) { return service.getById(id); }
    @PostMapping public Course create(@RequestBody Course c) { return service.save(c); }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { service.delete(id); }
}
