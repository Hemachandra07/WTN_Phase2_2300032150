package com.eventhub.event;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@SpringBootApplication
public class EventServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EventServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner seedEvents(CategoryRepository catRepo, EventRepository eventRepo) {
        return args -> {
            if (catRepo.count() == 0) {
                EventCategory tech = catRepo.save(new EventCategory("Tech Conference", "Keynotes, coding labs & networking"));
                EventCategory workshop = catRepo.save(new EventCategory("Workshop", "Hands-on technical bootcamps"));
                EventCategory cultural = catRepo.save(new EventCategory("Cultural Fest", "Music, arts and campus showcases"));

                eventRepo.save(new Event("National AI & Cloud Summit 2026", "Deep dive into Spring Cloud, Kafka & GenAI.",
                        "Bengaluru", "Wipro Convention Hall", LocalDate.now().plusDays(15), 499.0, 200, 185, tech, "organizer"));
                eventRepo.save(new Event("React & Microservices Bootcamp", "Full-day hands-on architecture workshop.",
                        "Hyderabad", "Tech Park Auditorium", LocalDate.now().plusDays(22), 299.0, 100, 82, workshop, "organizer"));
                eventRepo.save(new Event("Campus Innovation & Music Night", "Student startup pitches and live concert.",
                        "Chennai", "Main Open Arena", LocalDate.now().plusDays(30), 199.0, 500, 410, cultural, "organizer"));
            }
        };
    }
}

@Entity @Table(name = "categories")
class EventCategory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank @Column(unique = true, nullable = false)
    private String name;
    private String description;

    public EventCategory() {}
    public EventCategory(String name, String description) { this.name = name; this.description = description; }
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
}

@Entity @Table(name = "events")
class Event {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank private String title;
    @Column(length = 1000) private String description;
    @NotBlank private String city;
    @NotBlank private String venue;
    @NotNull private LocalDate eventDate;
    @NotNull @Min(0) private Double ticketPrice;
    @NotNull @Min(1) private Integer totalSeats;
    @NotNull @Min(0) private Integer availableSeats;
    @ManyToOne @JoinColumn(name = "category_id") private EventCategory category;
    private String organizerUsername;

    public Event() {}
    public Event(String title, String description, String city, String venue, LocalDate eventDate,
                 Double ticketPrice, Integer totalSeats, Integer availableSeats,
                 EventCategory category, String organizerUsername) {
        this.title = title; this.description = description; this.city = city; this.venue = venue;
        this.eventDate = eventDate; this.ticketPrice = ticketPrice; this.totalSeats = totalSeats;
        this.availableSeats = availableSeats; this.category = category; this.organizerUsername = organizerUsername;
    }

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; } public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public String getCity() { return city; } public void setCity(String city) { this.city = city; }
    public String getVenue() { return venue; } public void setVenue(String venue) { this.venue = venue; }
    public LocalDate getEventDate() { return eventDate; } public void setEventDate(LocalDate eventDate) { this.eventDate = eventDate; }
    public Double getTicketPrice() { return ticketPrice; } public void setTicketPrice(Double ticketPrice) { this.ticketPrice = ticketPrice; }
    public Integer getTotalSeats() { return totalSeats; } public void setTotalSeats(Integer totalSeats) { this.totalSeats = totalSeats; }
    public Integer getAvailableSeats() { return availableSeats; } public void setAvailableSeats(Integer availableSeats) { this.availableSeats = availableSeats; }
    public EventCategory getCategory() { return category; } public void setCategory(EventCategory category) { this.category = category; }
    public String getOrganizerUsername() { return organizerUsername; } public void setOrganizerUsername(String organizerUsername) { this.organizerUsername = organizerUsername; }
}

interface CategoryRepository extends JpaRepository<EventCategory, Long> {}
interface EventRepository extends JpaRepository<Event, Long> {}

@RestController
@RequestMapping("/categories")
@CrossOrigin(origins = "*")
class CategoryController {
    private final CategoryRepository repo;
    CategoryController(CategoryRepository repo) { this.repo = repo; }
    @GetMapping public List<EventCategory> all() { return repo.findAll(); }
    @PostMapping public ResponseEntity<EventCategory> create(@Valid @RequestBody EventCategory c) {
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(c));
    }
}

@RestController
@RequestMapping("/events")
@CrossOrigin(origins = "*")
class EventController {
    private final EventRepository repo;
    private final CategoryRepository catRepo;
    EventController(EventRepository repo, CategoryRepository catRepo) { this.repo = repo; this.catRepo = catRepo; }

    @GetMapping
    public List<Event> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Double maxPrice) {
        return repo.findAll().stream()
                .filter(e -> q == null || q.isBlank() ||
                        (e.getTitle() + " " + e.getDescription()).toLowerCase().contains(q.toLowerCase()))
                .filter(e -> city == null || city.isBlank() || e.getCity().equalsIgnoreCase(city))
                .filter(e -> categoryId == null || (e.getCategory() != null && e.getCategory().getId().equals(categoryId)))
                .filter(e -> maxPrice == null || e.getTicketPrice() <= maxPrice)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        return repo.findById(id).<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Event not found")));
    }

    @PostMapping
    public ResponseEntity<Event> create(@Valid @RequestBody Event event,
                                        @RequestHeader(value = "X-User-Name", required = false) String user) {
        if (event.getCategory() != null && event.getCategory().getId() != null) {
            catRepo.findById(event.getCategory().getId()).ifPresent(event::setCategory);
        }
        if (event.getAvailableSeats() == null) event.setAvailableSeats(event.getTotalSeats());
        if (event.getOrganizerUsername() == null) event.setOrganizerUsername(user != null ? user : "organizer");
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(event));
    }

    @PutMapping("/{id}/reserve")
    public ResponseEntity<?> reserveSeats(@PathVariable Long id, @RequestParam(defaultValue = "1") int qty) {
        if (qty <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Quantity must be at least 1"));
        }
        return repo.findById(id).<ResponseEntity<?>>map(e -> {
            if (e.getAvailableSeats() < qty) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", "Not enough seats available"));
            }
            e.setAvailableSeats(e.getAvailableSeats() - qty);
            return ResponseEntity.ok(repo.save(e));
        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Event not found")));
    }

    @PutMapping("/{id}/release")
    public ResponseEntity<?> releaseSeats(@PathVariable Long id, @RequestParam(defaultValue = "1") int qty) {
        if (qty <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Quantity must be at least 1"));
        }
        return repo.findById(id).<ResponseEntity<?>>map(e -> {
            e.setAvailableSeats(Math.min(e.getTotalSeats(), e.getAvailableSeats() + qty));
            return ResponseEntity.ok(repo.save(e));
        }).orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Event not found")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @RestControllerAdvice
    static class EventExceptionHandler {
        @ExceptionHandler(org.springframework.web.bind.MethodArgumentNotValidException.class)
        public ResponseEntity<Map<String, Object>> handleValidation(org.springframework.web.bind.MethodArgumentNotValidException ex) {
            java.util.Map<String, String> details = new java.util.HashMap<>();
            ex.getBindingResult().getFieldErrors().forEach(e -> details.put(e.getField(), e.getDefaultMessage()));
            return ResponseEntity.badRequest().body(Map.of("error", "Validation failed", "details", details));
        }
    }
}
