package com.wipro.jpaadv.controller;

import com.wipro.jpaadv.entity.Student;
import com.wipro.jpaadv.repository.StudentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentRepository repository;

    public StudentController(StudentRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public Page<Student> getStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "studentName") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        Sort sort = direction.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return repository.findAll(PageRequest.of(page, size, sort));
    }

    @GetMapping("/department/{name}")
    public Page<Student> getByDepartment(
            @PathVariable String name,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return repository.findByDepartment_Name(name, PageRequest.of(page, size, Sort.by("marks").descending()));
    }

    @GetMapping("/top")
    public List<Student> getTopPerformers(@RequestParam(defaultValue = "80") Double minMarks) {
        return repository.findTopPerformers(minMarks);
    }

    @GetMapping("/by-course")
    public List<Student> getByCourse(@RequestParam String title) {
        return repository.findStudentsByCourseTitle(title);
    }

    @GetMapping("/department/{name}/average")
    public Double getAverageByDept(@PathVariable String name) {
        return repository.findAverageMarksByDepartment(name);
    }
}
