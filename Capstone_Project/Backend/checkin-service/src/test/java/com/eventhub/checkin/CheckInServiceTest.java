package com.eventhub.checkin;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {"eureka.client.enabled=false", "app.kafka.enabled=false"})
@AutoConfigureMockMvc
class CheckInServiceTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper mapper;

    @Test
    void checkInPreventsDuplicateAndRejectsBlankCode() throws Exception {
        mockMvc.perform(post("/checkins")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of("ticketCode", "  ", "eventId", 1))))
                .andExpect(status().isBadRequest());

        String payload = mapper.writeValueAsString(Map.of(
                "ticketCode", "evh-test1234",
                "eventId", 1,
                "attendeeUsername", "student"));

        mockMvc.perform(post("/checkins")
                        .header("X-User-Name", "organizer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ticketCode").value("EVH-TEST1234"))
                .andExpect(jsonPath("$.verifiedBy").value("organizer"));

        mockMvc.perform(post("/checkins")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isConflict());
    }
}
