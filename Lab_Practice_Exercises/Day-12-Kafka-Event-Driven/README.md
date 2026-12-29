# Day 12 – Event-Driven Microservices using Apache Kafka

## Workflow
```mermaid
flowchart LR
    S["Student Service\n(POST /students)"] --> P["StudentEventProducer"]
    P --> T[("Kafka Topic:\nstudent-events")]
    T --> C["MarksEventConsumer\n(marks-service-group)"]
    C --> M["Marks Service\n(Initialize Transcript)"]
```

## Setup Commands
```bash
# 1. Start Zookeeper + Kafka
docker compose up -d

# 2. Create topic
docker exec -it $(docker ps -qf "ancestor=confluentinc/cp-kafka:7.6.1") \
  kafka-topics --create --topic student-events --bootstrap-server localhost:9092 --partitions 1 --replication-factor 1

# 3. Inspect events
docker exec -it $(docker ps -qf "ancestor=confluentinc/cp-kafka:7.6.1") \
  kafka-console-consumer --topic student-events --from-beginning --bootstrap-server localhost:9092
```
