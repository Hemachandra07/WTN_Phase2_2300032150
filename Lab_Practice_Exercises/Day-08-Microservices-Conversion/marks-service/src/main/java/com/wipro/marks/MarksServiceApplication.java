package com.wipro.marks;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@SpringBootApplication
public class MarksServiceApplication {
    public static void main(String[] args) { SpringApplication.run(MarksServiceApplication.class, args); }
}

@Entity @Table(name = "marks")
class MarkRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long studentId;
    private Long courseId;
    private Double score;
    private String grade;

    public MarkRecord() {}
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; } public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCourseId() { return courseId; } public void setCourseId(Long courseId) { this.courseId = courseId; }
    public Double getScore() { return score; } public void setScore(Double score) { this.score = score; }
    public String getGrade() { return grade; } public void setGrade(String grade) { this.grade = grade; }
}

interface MarksRepository extends JpaRepository<MarkRecord, Long> {
    List<MarkRecord> findByStudentId(Long studentId);
}

@Service
class MarksService {
    private final MarksRepository repo;
    MarksService(MarksRepository repo) { this.repo = repo; }
    List<MarkRecord> getAll() { return repo.findAll(); }
    List<MarkRecord> getByStudent(Long sid) { return repo.findByStudentId(sid); }
    MarkRecord save(MarkRecord m) {
        if (m.getScore() != null) {
            m.setGrade(m.getScore() >= 90 ? "A+" : m.getScore() >= 75 ? "A" : m.getScore() >= 60 ? "B" : m.getScore() >= 40 ? "C" : "F");
        }
        return repo.save(m);
    }
}

@RestController @RequestMapping("/marks")
class MarksController {
    private final MarksService service;
    MarksController(MarksService service) { this.service = service; }
    @GetMapping public List<MarkRecord> all() { return service.getAll(); }
    @GetMapping("/student/{studentId}") public List<MarkRecord> byStudent(@PathVariable Long studentId) { return service.getByStudent(studentId); }
    @PostMapping public MarkRecord create(@RequestBody MarkRecord m) { return service.save(m); }
}
