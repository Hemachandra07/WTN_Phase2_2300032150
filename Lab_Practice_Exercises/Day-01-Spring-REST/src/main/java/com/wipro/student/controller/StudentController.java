package com.wipro.student.controller;

import com.wipro.student.model.Student;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/students")
@CrossOrigin(origins = "*")
public class StudentController {

    private final Map<Long, Student> studentStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public StudentController() {
        saveSeed(new Student(null, "Aarav Sharma", "CSE", "aarav.sharma@wipro.edu", 88.5));
        saveSeed(new Student(null, "Priya Nair", "ECE", "priya.nair@wipro.edu", 92.0));
        saveSeed(new Student(null, "Rohan Verma", "IT", "rohan.verma@wipro.edu", 76.0));
    }

    private void saveSeed(Student student) {
        long id = idGenerator.getAndIncrement();
        student.setStudentId(id);
        studentStore.put(id, student);
    }

    @GetMapping
    public List<Student> getAllStudents() {
        return new ArrayList<>(studentStore.values());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getStudentById(@PathVariable Long id) {
        Student student = studentStore.get(id);
        return student != null ? ResponseEntity.ok(student) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        long id = student.getStudentId() != null ? student.getStudentId() : idGenerator.getAndIncrement();
        student.setStudentId(id);
        studentStore.put(id, student);
        return ResponseEntity.status(HttpStatus.CREATED).body(student);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Student> updateStudent(@PathVariable Long id, @RequestBody Student updated) {
        if (!studentStore.containsKey(id)) {
            return ResponseEntity.notFound().build();
        }
        updated.setStudentId(id);
        studentStore.put(id, updated);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {
        return studentStore.remove(id) != null
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}
