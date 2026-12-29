package com.wipro.testing.service;

import com.wipro.testing.model.Student;
import com.wipro.testing.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public Student createStudent(Student student) {
        return repository.save(student);
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    public Student getStudentById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Student not found with id: " + id));
    }

    public void deleteStudent(Long id) {
        if (!repository.existsById(id)) {
            throw new NoSuchElementException("Student not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
