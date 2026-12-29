package com.wipro.student;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@SpringBootApplication
public class StudentServiceApplication {
    public static void main(String[] args) { SpringApplication.run(StudentServiceApplication.class, args); }
}

@Entity @Table(name = "students")
class Student {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String department;
    private String email;

    public Student() {}
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getDepartment() { return department; } public void setDepartment(String department) { this.department = department; }
    public String getEmail() { return email; } public void setEmail(String email) { this.email = email; }
}

interface StudentRepository extends JpaRepository<Student, Long> {}

@Service
class StudentService {
    private final StudentRepository repo;
    StudentService(StudentRepository repo) { this.repo = repo; }
    List<Student> getAll() { return repo.findAll(); }
    Student getById(Long id) { return repo.findById(id).orElseThrow(); }
    Student save(Student s) { return repo.save(s); }
    void delete(Long id) { repo.deleteById(id); }
}

@RestController @RequestMapping("/students")
class StudentController {
    private final StudentService service;
    StudentController(StudentService service) { this.service = service; }
    @GetMapping public List<Student> all() { return service.getAll(); }
    @GetMapping("/{id}") public Student one(@PathVariable Long id) { return service.getById(id); }
    @PostMapping public Student create(@RequestBody Student s) { return service.save(s); }
    @DeleteMapping("/{id}") public void delete(@PathVariable Long id) { service.delete(id); }
}
