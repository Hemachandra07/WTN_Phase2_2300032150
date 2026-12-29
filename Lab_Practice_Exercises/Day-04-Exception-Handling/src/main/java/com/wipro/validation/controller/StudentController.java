package com.wipro.validation.controller;

import com.wipro.validation.exception.*;
import com.wipro.validation.model.StudentRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final Map<Long, StudentRequest> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(1);

    @PostMapping
    public ResponseEntity<StudentRequest> create(@Valid @RequestBody StudentRequest req) {
        boolean duplicate = store.values().stream()
                .anyMatch(s -> s.getEmail().equalsIgnoreCase(req.getEmail()));
        if (duplicate) {
            throw new DuplicateStudentException("Student with email already exists: " + req.getEmail());
        }
        if (req.getMarks() < 0 || req.getMarks() > 100) {
            throw new InvalidMarksException("Marks must be between 0 and 100");
        }
        long id = seq.getAndIncrement();
        req.setStudentId(id);
        store.put(id, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(req);
    }

    @GetMapping("/{id}")
    public StudentRequest getById(@PathVariable Long id) {
        StudentRequest student = store.get(id);
        if (student == null) {
            throw new StudentNotFoundException("Student not found with id: " + id);
        }
        return student;
    }

    @GetMapping
    public List<StudentRequest> getAll() {
        return new ArrayList<>(store.values());
    }
}
