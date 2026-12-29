package com.eventhub.checkin;

import jakarta.persistence.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@SpringBootApplication
public class CheckInServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CheckInServiceApplication.class, args);
    }
}

@Entity @Table(name = "checkins")
class CheckIn {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false) private String ticketCode;
    private Long eventId;
    private String attendeeUsername;
    private String verifiedBy;
    private Instant checkedInAt = Instant.now();

    public CheckIn() {}
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getTicketCode() { return ticketCode; } public void setTicketCode(String ticketCode) { this.ticketCode = ticketCode; }
    public Long getEventId() { return eventId; } public void setEventId(Long eventId) { this.eventId = eventId; }
    public String getAttendeeUsername() { return attendeeUsername; } public void setAttendeeUsername(String attendeeUsername) { this.attendeeUsername = attendeeUsername; }
    public String getVerifiedBy() { return verifiedBy; } public void setVerifiedBy(String verifiedBy) { this.verifiedBy = verifiedBy; }
    public Instant getCheckedInAt() { return checkedInAt; } public void setCheckedInAt(Instant checkedInAt) { this.checkedInAt = checkedInAt; }
}

interface CheckInRepository extends JpaRepository<CheckIn, Long> {
    boolean existsByTicketCode(String ticketCode);
    List<CheckIn> findByEventId(Long eventId);
}

@RestController
@RequestMapping("/checkins")
@CrossOrigin(origins = "*")
class CheckInController {
    private final CheckInRepository repo;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final boolean kafkaEnabled;

    CheckInController(CheckInRepository repo,
                      KafkaTemplate<String, String> kafkaTemplate,
                      @Value("${app.kafka.enabled:false}") boolean kafkaEnabled) {
        this.repo = repo; this.kafkaTemplate = kafkaTemplate; this.kafkaEnabled = kafkaEnabled;
    }

    @GetMapping public List<CheckIn> all() { return repo.findAll(); }

    @GetMapping("/event/{eventId}")
    public List<CheckIn> byEvent(@PathVariable Long eventId) { return repo.findByEventId(eventId); }

    @PostMapping
    public ResponseEntity<?> checkIn(@RequestBody CheckIn req,
                                     @RequestHeader(value = "X-User-Name", required = false) String staff) {
        if (req.getTicketCode() == null || req.getTicketCode().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Ticket code is required"));
        }
        String code = req.getTicketCode().trim().toUpperCase();
        req.setTicketCode(code);
        if (repo.existsByTicketCode(code)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Ticket already checked in: " + code));
        }
        req.setVerifiedBy(staff != null ? staff : "organizer");
        req.setCheckedInAt(Instant.now());
        CheckIn saved = repo.save(req);
        if (kafkaEnabled) {
            kafkaTemplate.send("checkin-events", saved.getTicketCode(),
                    "Attendee checked in: " + saved.getTicketCode() + " (Event #" + saved.getEventId() + ")");
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
