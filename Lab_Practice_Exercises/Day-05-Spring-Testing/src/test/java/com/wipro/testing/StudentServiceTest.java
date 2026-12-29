package com.wipro.testing;

import com.wipro.testing.model.Student;
import com.wipro.testing.repository.StudentRepository;
import com.wipro.testing.service.StudentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository repository;

    @InjectMocks
    private StudentService service;

    @Test
    void createStudent_returnsSavedStudent() {
        Student input = new Student(null, "Ananya", "CSE", "ananya@wipro.edu", 93.0);
        Student saved = new Student(1L, "Ananya", "CSE", "ananya@wipro.edu", 93.0);
        when(repository.save(input)).thenReturn(saved);

        Student result = service.createStudent(input);
        assertEquals(1L, result.getStudentId());
        assertEquals("Ananya", result.getStudentName());
        verify(repository, times(1)).save(input);
    }

    @Test
    void getStudentById_found() {
        Student s = new Student(1L, "Vikram", "ECE", "vikram@wipro.edu", 85.0);
        when(repository.findById(1L)).thenReturn(Optional.of(s));

        Student found = service.getStudentById(1L);
        assertEquals("Vikram", found.getStudentName());
        verify(repository).findById(1L);
    }

    @Test
    void getStudentById_notFound_throwsException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.getStudentById(99L));
        verify(repository).findById(99L);
    }

    @Test
    void deleteStudent_existing_deletesSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.deleteStudent(1L);
        verify(repository).existsById(1L);
        verify(repository).deleteById(1L);
    }
}
