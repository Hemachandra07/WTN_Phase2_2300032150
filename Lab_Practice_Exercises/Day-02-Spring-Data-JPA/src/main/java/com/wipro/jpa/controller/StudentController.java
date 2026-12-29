package com.wipro.jpa.controller;

import com.wipro.jpa.entity.Student;
import com.wipro.jpa.repository.StudentRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
@CrossOrigin(origins = "*")
public class StudentController {

    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ResponseEntity<Student> save(@RequestBody Student student) {
        return ResponseEntity.status(HttpStatus.CREATED).body(repository.save(student));
    }

    @GetMapping
    public List<Student> findAll() {
        return repository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> findById(@PathVariable Long id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteById(@PathVariable Long id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/department/{department}")
    public List<Student> findByDepartment(@PathVariable String department) {
        return repository.findByDepartment(department);
    }

    @GetMapping("/name/{name}")
    public List<Student> findByStudentName(@PathVariable String name) {
        return repository.findByStudentName(name);
    }

    @GetMapping("/marks-greater-than/{marks}")
    public List<Student> findByMarksGreaterThan(@PathVariable Double marks) {
        return repository.findByMarksGreaterThan(marks);
    }
}
