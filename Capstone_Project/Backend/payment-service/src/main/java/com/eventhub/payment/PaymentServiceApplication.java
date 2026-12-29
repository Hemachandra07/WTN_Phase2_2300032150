package com.eventhub.payment;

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
import java.util.UUID;

@SpringBootApplication
public class PaymentServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}

@Entity @Table(name = "payments")
class Payment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true) private String transactionId;
    private String ticketCode;
    private String payerUsername;
    private Double amount;
    private String method; // UPI, CARD, NETBANKING
    private String status; // SUCCESS, FAILED
    private Instant paidAt = Instant.now();

    public Payment() {}
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getTransactionId() { return transactionId; } public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getTicketCode() { return ticketCode; } public void setTicketCode(String ticketCode) { this.ticketCode = ticketCode; }
    public String getPayerUsername() { return payerUsername; } public void setPayerUsername(String payerUsername) { this.payerUsername = payerUsername; }
    public Double getAmount() { return amount; } public void setAmount(Double amount) { this.amount = amount; }
    public String getMethod() { return method; } public void setMethod(String method) { this.method = method; }
    public String getStatus() { return status; } public void setStatus(String status) { this.status = status; }
    public Instant getPaidAt() { return paidAt; } public void setPaidAt(Instant paidAt) { this.paidAt = paidAt; }
}

interface PaymentRepository extends JpaRepository<Payment, Long> {}

@RestController
@RequestMapping("/payments")
@CrossOrigin(origins = "*")
class PaymentController {
    private final PaymentRepository repo;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final boolean kafkaEnabled;

    PaymentController(PaymentRepository repo,
                      KafkaTemplate<String, String> kafkaTemplate,
                      @Value("${app.kafka.enabled:false}") boolean kafkaEnabled) {
        this.repo = repo; this.kafkaTemplate = kafkaTemplate; this.kafkaEnabled = kafkaEnabled;
    }

    @GetMapping public List<Payment> all() { return repo.findAll(); }

    @PostMapping
    public ResponseEntity<?> process(@RequestBody Payment req) {
        if (req.getAmount() == null || req.getAmount() < 0) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", "Amount must be non-negative"));
        }
        if (req.getTicketCode() == null || req.getTicketCode().isBlank()) {
            return ResponseEntity.badRequest().body(java.util.Map.of("error", "Ticket code is required"));
        }
        String txn = "TXN-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        req.setTransactionId(txn);
        req.setStatus("SUCCESS");
        req.setPaidAt(Instant.now());
        Payment saved = repo.save(req);
        if (kafkaEnabled) {
            kafkaTemplate.send("payment-events", txn,
                    "Payment " + saved.getStatus() + ": " + txn + " INR " + saved.getAmount() + " for ticket " + saved.getTicketCode());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }
}
