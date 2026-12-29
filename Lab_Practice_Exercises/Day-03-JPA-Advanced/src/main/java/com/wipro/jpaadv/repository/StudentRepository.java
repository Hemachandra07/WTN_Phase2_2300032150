package com.wipro.jpaadv.repository;

import com.wipro.jpaadv.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Page<Student> findByDepartment_Name(String departmentName, Pageable pageable);

    // Custom JPQL queries
    @Query("SELECT s FROM Student s WHERE s.marks >= :minMarks ORDER BY s.marks DESC")
    List<Student> findTopPerformers(@Param("minMarks") Double minMarks);

    @Query("SELECT s FROM Student s JOIN s.courses c WHERE c.title = :courseTitle")
    List<Student> findStudentsByCourseTitle(@Param("courseTitle") String courseTitle);

    @Query("SELECT AVG(s.marks) FROM Student s WHERE s.department.name = :dept")
    Double findAverageMarksByDepartment(@Param("dept") String dept);
}
