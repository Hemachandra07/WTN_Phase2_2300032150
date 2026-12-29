package com.wipro.jpa;

import com.wipro.jpa.entity.Student;
import com.wipro.jpa.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository repository;

    @Test
    void customFinderMethodsWork() {
        repository.save(new Student("Aarav", "CSE", "aarav@wipro.edu", 88.0));
        repository.save(new Student("Priya", "ECE", "priya@wipro.edu", 92.5));
        repository.save(new Student("Kiran", "CSE", "kiran@wipro.edu", 71.0));

        assertThat(repository.findByDepartment("CSE")).hasSize(2);
        assertThat(repository.findByStudentName("Priya")).hasSize(1);
        List<Student> top = repository.findByMarksGreaterThan(80.0);
        assertThat(top).hasSize(2);
    }
}
