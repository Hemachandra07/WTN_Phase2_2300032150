package com.wipro.student;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.wipro.student.model.Student;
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
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void crudEndpointsWork() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentName").value("Aarav Sharma"));

        Student newStudent = new Student(99L, "Divya Patel", "CSE", "divya@wipro.edu", 95.0);
        mockMvc.perform(post("/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newStudent)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.studentId").value(99));

        mockMvc.perform(get("/students/99"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("CSE"));

        newStudent.setMarks(97.5);
        mockMvc.perform(put("/students/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(newStudent)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(97.5));

        mockMvc.perform(delete("/students/99"))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/students/99"))
                .andExpect(status().isNotFound());
    }
}
