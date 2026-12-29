package com.eventhub.ticket;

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
class TicketServiceTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper mapper;

    @Test
    void bookingGeneratesTicketCodeAndQrImage() throws Exception {
        mockMvc.perform(post("/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(Map.of(
                                "eventId", 1,
                                "eventTitle", "National AI & Cloud Summit 2026",
                                "attendeeUsername", "student",
                                "quantity", 2,
                                "totalAmount", 998.0))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ticketCode").exists())
                .andExpect(jsonPath("$.qrCodeBase64").value(org.hamcrest.Matchers.startsWith("data:image/png;base64,")));
    }
}
