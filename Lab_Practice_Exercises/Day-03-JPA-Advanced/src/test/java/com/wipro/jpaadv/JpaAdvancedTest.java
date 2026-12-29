package com.wipro.jpaadv;

import com.wipro.jpaadv.entity.*;
import com.wipro.jpaadv.repository.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class JpaAdvancedTest {

    @Autowired private StudentRepository studentRepo;
    @Autowired private DepartmentRepository deptRepo;
    @Autowired private CourseRepository courseRepo;

    @Test
    void relationshipsPaginationAndJpqlWork() {
        Department cse = deptRepo.save(new Department("CSE"));
        Department ece = deptRepo.save(new Department("ECE"));
        Course java = courseRepo.save(new Course("Java Full Stack", 4));
        Course react = courseRepo.save(new Course("React JS", 3));

        Student s1 = new Student("Aarav", "aarav@wipro.edu", 90.0, new Address("Bengaluru", "KA", "560001"), cse);
        s1.getCourses().add(java);
        s1.getCourses().add(react);
        studentRepo.save(s1);

        Student s2 = new Student("Priya", "priya@wipro.edu", 82.0, new Address("Chennai", "TN", "600001"), cse);
        s2.getCourses().add(java);
        studentRepo.save(s2);

        Student s3 = new Student("Rohan", "rohan@wipro.edu", 75.0, new Address("Hyderabad", "TS", "500001"), ece);
        studentRepo.save(s3);

        Page<Student> page = studentRepo.findAll(PageRequest.of(0, 2, Sort.by("marks").descending()));
        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getContent().get(0).getStudentName()).isEqualTo("Aarav");

        assertThat(studentRepo.findTopPerformers(80.0)).hasSize(2);
        assertThat(studentRepo.findStudentsByCourseTitle("Java Full Stack")).hasSize(2);
        assertThat(studentRepo.findAverageMarksByDepartment("CSE")).isEqualTo(86.0);
    }
}
