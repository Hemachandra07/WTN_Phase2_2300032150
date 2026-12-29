package com.eventhub.notification;

import jakarta.persistence.*;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@SpringBootApplication
public class NotificationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}

@Entity @Table(name = "notifications")
class NotificationLog {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String topic;
    private String message;
    private Instant receivedAt = Instant.now();

    public NotificationLog() {}
    public NotificationLog(String topic, String message) { this.topic = topic; this.message = message; }
    public Long getId() { return id; }
    public String getTopic() { return topic; }
    public String getMessage() { return message; }
    public Instant getReceivedAt() { return receivedAt; }
}

interface NotificationRepository extends JpaRepository<NotificationLog, Long> {}

@Service
class EventHubKafkaConsumer {
    private final NotificationRepository repo;
    EventHubKafkaConsumer(NotificationRepository repo) { this.repo = repo; }

    @KafkaListener(topics = "ticket-events", groupId = "eventhub-notifications", autoStartup = "${app.kafka.enabled:false}")
    public void onTicketBooked(String message) {
        repo.save(new NotificationLog("ticket-events", message));
    }

    @KafkaListener(topics = "payment-events", groupId = "eventhub-notifications", autoStartup = "${app.kafka.enabled:false}")
    public void onPaymentProcessed(String message) {
        repo.save(new NotificationLog("payment-events", message));
    }

    @KafkaListener(topics = "checkin-events", groupId = "eventhub-notifications", autoStartup = "${app.kafka.enabled:false}")
    public void onCheckIn(String message) {
        repo.save(new NotificationLog("checkin-events", message));
    }
}

@RestController
@RequestMapping("/notifications")
@CrossOrigin(origins = "*")
class NotificationController {
    private final NotificationRepository repo;
    NotificationController(NotificationRepository repo) { this.repo = repo; }

    @GetMapping public List<NotificationLog> all() { return repo.findAll(); }
    @PostMapping public NotificationLog create(@RequestBody NotificationLog log) { return repo.save(log); }
}
