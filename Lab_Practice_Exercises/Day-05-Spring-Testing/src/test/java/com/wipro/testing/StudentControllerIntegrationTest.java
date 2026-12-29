package com.wipro.testing;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wipro.testing.model.Student;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void restIntegrationFlow() throws Exception {
        Student student = new Student(null, "Karthik", "IT", "karthik@wipro.edu", 89.0);
        String response = mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(student)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentName").value("Karthik"))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(response).get("studentId").asLong();

        mockMvc.perform(get("/students/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("karthik@wipro.edu"));

        mockMvc.perform(delete("/students/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/students/" + id))
                .andExpect(status().isNotFound());
    }
}
