package com.wipro.openapi.controller;

import com.wipro.openapi.model.StudentDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/students")
@Tag(name = "Students", description = "CRUD operations for managing students")
public class StudentController {

    private final Map<Long, StudentDto> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(1);

    @Operation(summary = "List all students", description = "Returns all student records")
    @ApiResponse(responseCode = "200", description = "Students retrieved successfully")
    @GetMapping
    public List<StudentDto> getAll() {
        return new ArrayList<>(store.values());
    }

    @Operation(summary = "Get student by ID", description = "Fetches a single student record by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student found",
                    content = @Content(schema = @Schema(implementation = StudentDto.class))),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<StudentDto> getById(@Parameter(description = "Student ID", example = "1") @PathVariable Long id) {
        StudentDto s = store.get(id);
        return s != null ? ResponseEntity.ok(s) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Create a student", description = "Registers a new student")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Student created"),
            @ApiResponse(responseCode = "400", description = "Invalid student payload")
    })
    @PostMapping
    public ResponseEntity<StudentDto> create(@RequestBody StudentDto student) {
        long id = seq.getAndIncrement();
        student.setStudentId(id);
        store.put(id, student);
        return ResponseEntity.status(HttpStatus.CREATED).body(student);
    }

    @Operation(summary = "Update a student", description = "Updates an existing student record")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student updated"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<StudentDto> update(@PathVariable Long id, @RequestBody StudentDto student) {
        if (!store.containsKey(id)) return ResponseEntity.notFound().build();
        student.setStudentId(id);
        store.put(id, student);
        return ResponseEntity.ok(student);
    }

    @Operation(summary = "Delete a student", description = "Removes a student by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Student deleted"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return store.remove(id) != null ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
