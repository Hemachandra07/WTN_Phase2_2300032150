package com.wipro.monolith.marks;

import jakarta.persistence.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Entity
@Table(name = "marks")
class Mark {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long studentId;
    private Long courseId;
    private Double score;

    public Mark() {}
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }
    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }
}

interface MarkRepository extends JpaRepository<Mark, Long> {}

@RestController
@RequestMapping("/api/marks")
public class MarksController {
    private final MarkRepository repo;
    public MarksController(MarkRepository repo) { this.repo = repo; }
    @GetMapping public List<Mark> getAll() { return repo.findAll(); }
    @PostMapping public Mark create(@RequestBody Mark m) { return repo.save(m); }
}
