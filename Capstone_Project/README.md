# EventHub – Event Management and Ticket Booking System

> **Wipro TalentNext Full Stack Capstone Project**

## Problem Statement
Develop an event management platform that allows organizers to create events, manage registrations, sell tickets, and track attendee information — with QR-code-based entry passes, JWT security, microservices architecture, MySQL persistence, and Apache Kafka event messaging.

## Architecture Diagram
```mermaid
flowchart TB
    UI["React Frontend (Vite :5173)\nEvents | Booking | QR Pass | Check-In | Reports"]
    GW["Spring Cloud API Gateway (:8080)\nRouting • CORS • JWT Validation"]
    EUR["Eureka Discovery Server (:8761)"]

    subgraph Services["Spring Boot Microservices"]
        AUTH["AuthService (:8081)\nJWT • BCrypt • RBAC"]
        EVT["EventService (:8082)\nEvents • Categories • Search"]
        ORG["OrganizerService (:8083)\nProfiles • Reports"]
        TKT["TicketService (:8084)\nBooking • ZXing QR Code"]
        PAY["PaymentService (:8085)\nUPI/Card/NetBanking"]
        CHK["CheckInService (:8086)\nOne-Time QR Verification"]
        NOTIF["NotificationService (:8087)\nKafka Event Consumer"]
    end

    KAFKA[("Apache Kafka (:9092)\nticket-events | payment-events | checkin-events")]
    DB[("MySQL 8 / H2 Databases")]

    UI -->|REST + Bearer JWT| GW
    GW --> AUTH & EVT & ORG & TKT & PAY & CHK & NOTIF
    AUTH & EVT & ORG & TKT & PAY & CHK & NOTIF -.registers.-> EUR
    TKT -->|ticket-events| KAFKA
    PAY -->|payment-events| KAFKA
    CHK -->|checkin-events| KAFKA
    KAFKA --> NOTIF
    AUTH & EVT & ORG & TKT & PAY & CHK & NOTIF --> DB
```

## Functional Modules
1. **User Registration & Login** (`auth-service`, JWT + BCrypt + roles `ADMIN`, `ORGANIZER`, `ATTENDEE`)
2. **Event Creation & Management** (`event-service`)
3. **Event Category Management** (`event-service`)
4. **Event Search & Filtering** (keyword, city, category, max price)
5. **Online Ticket Booking** (`ticket-service` + seat reservation on `event-service`)
6. **Payment Processing** (`payment-service` — UPI, Card, NetBanking)
7. **QR Code Ticket Generation** (`ticket-service` — real Base64 PNG QR via ZXing)
8. **Event Check-in Management** (`checkin-service` — duplicate check-in protection)
9. **Booking & Attendance Reports** (`organizer-service` — `/reports/summary`)

## Service Ports
| Service | Port | Key Endpoints |
| --- | --- | --- |
| `eureka-server` | `8761` | Eureka Dashboard |
| `api-gateway` | `8080` | `/api/**` (JWT validated) |
| `auth-service` | `8081` | `/auth/register`, `/auth/login`, `/auth/validate` |
| `event-service` | `8082` | `/events`, `/events/{id}/reserve`, `/categories` |
| `organizer-service` | `8083` | `/organizers`, `/reports/summary` |
| `ticket-service` | `8084` | `/tickets`, `/tickets/code/{code}` |
| `payment-service` | `8085` | `/payments` |
| `checkin-service` | `8086` | `/checkins`, `/checkins/event/{eventId}` |
| `notification-service` | `8087` | `/notifications` |
| `Frontend` (React + Vite) | `5173` | Full SPA UI |

## Demo Credentials (Auto-seeded)
| Username | Password | Role |
| --- | --- | --- |
| `admin` | `admin123` | `ADMIN` |
| `organizer` | `org123` | `ORGANIZER` |
| `student` | `student123` | `ATTENDEE` |

## How to Run
```bash
# Optional: Start MySQL 8 + Zookeeper + Kafka
docker compose up -d

# Start Backend Microservices (separate terminals)
cd Backend/eureka-server && mvn spring-boot:run
cd Backend/auth-service && mvn spring-boot:run
cd Backend/event-service && mvn spring-boot:run
cd Backend/organizer-service && mvn spring-boot:run
cd Backend/ticket-service && mvn spring-boot:run
cd Backend/payment-service && mvn spring-boot:run
cd Backend/checkin-service && mvn spring-boot:run
cd Backend/notification-service && mvn spring-boot:run
cd Backend/api-gateway && mvn spring-boot:run

# Start React Frontend
cd Frontend && npm install && npm run dev
```

## Case Study Demo Flow
1. Log in as `organizer` / `org123` → create a technical conference in **Create Event**.
2. Log in as `student` / `student123` → search/filter the conference in **Events** → click **Book Ticket** → complete UPI payment → receive **QR Code Entry Pass** in **My QR Tickets**.
3. Log back in as `organizer` → verify the ticket code in **Check-In** → duplicate scan returns `409 Conflict`.
4. View **Reports** for live total events, tickets sold, check-ins, revenue, and attendance rate.
