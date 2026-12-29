package com.wipro.kafka;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
public class MarksEventConsumer {

    @KafkaListener(topics = "student-events", groupId = "marks-service-group")
    public void onStudentRegistered(StudentRegisteredEvent event) {
        System.out.println("[KAFKA CONSUMER - Marks Service] Received registration event for student: "
                + event.studentName() + " (ID=" + event.studentId() + ", Dept=" + event.department() + ")");
        // Initializes empty marks transcript / welcome notification in Marks Service
    }
}
