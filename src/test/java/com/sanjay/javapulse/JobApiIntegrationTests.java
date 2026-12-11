package com.sanjay.javapulse;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc
class JobApiIntegrationTests {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthEndpointIsAvailable() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void acceptsAValidJobAndReturnsItsIdentifier() throws Exception {
        mockMvc.perform(post("/api/v1/jobs")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Integration test job",
                                  "handler": "echo",
                                  "payload": {"message": "test"},
                                  "priority": "NORMAL",
                                  "maxAttempts": 2
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.status").isNotEmpty());
    }

    @Test
    void rejectsUnknownHandler() throws Exception {
        mockMvc.perform(post("/api/v1/jobs")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {"name":"Invalid job","handler":"missing-handler"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Unknown handler: missing-handler"));
    }
}
