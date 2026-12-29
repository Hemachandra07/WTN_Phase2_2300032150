package com.eventhub.ticket;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.*;

@SpringBootApplication
public class TicketServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(TicketServiceApplication.class, args);
    }
}

@Entity @Table(name = "tickets")
class Ticket {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String ticketCode;

    @NotNull private Long eventId;
    @NotBlank private String eventTitle;
    @NotBlank private String attendeeUsername;
    @NotNull @Min(1) private Integer quantity;
    @NotNull @Min(0) private Double totalAmount;
    private String status; // BOOKED, PAID, CANCELLED
    @Column(length = 4000) private String qrCodeBase64;
    private Instant bookedAt = Instant.now();

    public Ticket() {}
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getTicketCode() { return ticketCode; } public void setTicketCode(String ticketCode) { this.ticketCode = ticketCode; }
    public Long getEventId() { return eventId; } public void setEventId(Long eventId) { this.eventId = eventId; }
    public String getEventTitle() { return eventTitle; } public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }
    public String getAttendeeUsername() { return attendeeUsername; } public void setAttendeeUsername(String attendeeUsername) { this.attendeeUsername = attendeeUsername; }
    public Integer getQuantity() { return quantity; } public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public Double getTotalAmount() { return totalAmount; } public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public String getQrCodeBase64() { return qrCodeBase64; } public void setQrCodeBase64(String qrCodeBase64) { this.qrCodeBase64 = qrCodeBase64; }
    public Instant getBookedAt() { return bookedAt; } public void setBookedAt(Instant bookedAt) { this.bookedAt = bookedAt; }
}

interface TicketRepository extends JpaRepository<Ticket, Long> {
    List<Ticket> findByAttendeeUsername(String username);
    Optional<Ticket> findByTicketCode(String ticketCode);
}

@Service
class QrCodeService {
    public String generateBase64Qr(String content) {
        try {
            QRCodeWriter writer = new QRCodeWriter();
            BitMatrix matrix = writer.encode(content, BarcodeFormat.QR_CODE, 220, 220);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return "data:image/png;base64," + Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (Exception ex) {
            throw new IllegalStateException("Failed to generate QR code", ex);
        }
    }
}

@RestController
@RequestMapping("/tickets")
@CrossOrigin(origins = "*")
class TicketController {
    private final TicketRepository repo;
    private final QrCodeService qrService;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final boolean kafkaEnabled;

    TicketController(TicketRepository repo,
                     QrCodeService qrService,
                     KafkaTemplate<String, String> kafkaTemplate,
                     @Value("${app.kafka.enabled:false}") boolean kafkaEnabled) {
        this.repo = repo;
        this.qrService = qrService;
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaEnabled = kafkaEnabled;
    }

    @GetMapping
    public List<Ticket> all(@RequestParam(required = false) String username) {
        return username == null || username.isBlank() ? repo.findAll() : repo.findByAttendeeUsername(username);
    }

    @GetMapping("/code/{ticketCode}")
    public ResponseEntity<?> byCode(@PathVariable String ticketCode) {
        return repo.findByTicketCode(ticketCode)
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Ticket not found")));
    }

    @PostMapping
    public ResponseEntity<Ticket> book(@Valid @RequestBody Ticket req) {
        String code = "EVH-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        req.setTicketCode(code);
        req.setStatus("PAID");
        req.setBookedAt(Instant.now());
        String qrPayload = code + "|" + req.getEventId() + "|" + req.getAttendeeUsername();
        req.setQrCodeBase64(qrService.generateBase64Qr(qrPayload));

        Ticket saved = repo.save(req);
        if (kafkaEnabled) {
            kafkaTemplate.send("ticket-events", code,
                    "Ticket booked: " + code + " for " + saved.getEventTitle() + " by " + saved.getAttendeeUsername());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
