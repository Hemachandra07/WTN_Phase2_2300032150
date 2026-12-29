package com.eventhub.organizer;

import jakarta.persistence.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@SpringBootApplication
public class OrganizerServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(OrganizerServiceApplication.class, args);
    }

    @Bean RestTemplate restTemplate() { return new RestTemplate(); }

    @Bean
    CommandLineRunner seedOrganizers(OrganizerRepository repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.save(new Organizer("organizer", "Wipro Campus Events", "events@wipro.edu", "Bengaluru"));
            }
        };
    }
}

@Entity @Table(name = "organizers")
class Organizer {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(unique = true, nullable = false) private String username;
    private String organizationName;
    private String contactEmail;
    private String city;

    public Organizer() {}
    public Organizer(String username, String organizationName, String contactEmail, String city) {
        this.username = username; this.organizationName = organizationName;
        this.contactEmail = contactEmail; this.city = city;
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getUsername() { return username; } public void setUsername(String username) { this.username = username; }
    public String getOrganizationName() { return organizationName; } public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }
    public String getContactEmail() { return contactEmail; } public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public String getCity() { return city; } public void setCity(String city) { this.city = city; }
}

interface OrganizerRepository extends JpaRepository<Organizer, Long> {}

@RestController
@CrossOrigin(origins = "*")
class OrganizerController {
    private final OrganizerRepository repo;
    private final RestTemplate restTemplate;

    OrganizerController(OrganizerRepository repo, RestTemplate restTemplate) {
        this.repo = repo; this.restTemplate = restTemplate;
    }

    @GetMapping("/organizers")
    public List<Organizer> all() { return repo.findAll(); }

    @PostMapping("/organizers")
    public Organizer create(@RequestBody Organizer o) { return repo.save(o); }

    @GetMapping("/reports/summary")
    @SuppressWarnings("unchecked")
    public Map<String, Object> summary() {
        List<Map<String, Object>> events = safeList("http://localhost:8082/events");
        List<Map<String, Object>> tickets = safeList("http://localhost:8084/tickets");
        List<Map<String, Object>> checkins = safeList("http://localhost:8086/checkins");

        double revenue = tickets.stream()
                .mapToDouble(t -> ((Number) t.getOrDefault("totalAmount", 0)).doubleValue())
                .sum();

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("totalEvents", events.size());
        out.put("totalTicketsBooked", tickets.size());
        out.put("totalCheckIns", checkins.size());
        out.put("totalRevenue", revenue);
        out.put("attendanceRate", tickets.isEmpty() ? 0 : Math.round((checkins.size() * 100.0) / tickets.size()));
        return out;
    }

    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> safeList(String url) {
        try {
            List<Map<String, Object>> data = restTemplate.getForObject(url, List.class);
            return data != null ? data : List.of();
        } catch (Exception ex) {
            return List.of();
        }
    }
}
