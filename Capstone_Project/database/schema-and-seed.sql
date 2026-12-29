-- EventHub Capstone Database Schemas & Seed Data (MySQL 8)

CREATE DATABASE IF NOT EXISTS eventhub_authdb;
CREATE DATABASE IF NOT EXISTS eventhub_eventdb;
CREATE DATABASE IF NOT EXISTS eventhub_organizerdb;
CREATE DATABASE IF NOT EXISTS eventhub_ticketdb;
CREATE DATABASE IF NOT EXISTS eventhub_paymentdb;
CREATE DATABASE IF NOT EXISTS eventhub_checkindb;
CREATE DATABASE IF NOT EXISTS eventhub_notificationdb;

USE eventhub_eventdb;
CREATE TABLE IF NOT EXISTS categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(180) NOT NULL,
    description VARCHAR(1000),
    city VARCHAR(80) NOT NULL,
    venue VARCHAR(150) NOT NULL,
    event_date DATE NOT NULL,
    ticket_price DOUBLE NOT NULL,
    total_seats INT NOT NULL,
    available_seats INT NOT NULL,
    category_id BIGINT,
    organizer_username VARCHAR(80),
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

INSERT IGNORE INTO categories (name, description) VALUES
('Tech Conference', 'Keynotes, coding labs & networking'),
('Workshop', 'Hands-on technical bootcamps'),
('Cultural Fest', 'Music, arts and campus showcases');
