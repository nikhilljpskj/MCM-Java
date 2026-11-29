package com.mcm.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ==============================================================================
 * SystemStatusControllerTest (MockMvc Web Test)
 * ==============================================================================
 * Responsibility:
 * Verifies the /api/v1/status endpoint behavior, HTTP status code (200 OK),
 * Content-Type header (application/json), and JSON response properties.
 *
 * Laravel Equivalent:
 *   public function test_system_status_endpoint_returns_up() {
 *       $response = $this->getJson('/api/v1/status');
 *       $response->assertStatus(200)->assertJsonPath('status', 'UP');
 *   }
 *
 * Annotations:
 * @WebMvcTest(SystemStatusController.class): Slices the Spring context to test ONLY
 *   the web layer without loading the entire application context, making the test
 *   run extremely fast.
 * @Autowired: Tells Spring to inject the MockMvc testing helper.
 */
@WebMvcTest(SystemStatusController.class)
@AutoConfigureMockMvc(addFilters = false)
class SystemStatusControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("GET /api/v1/status should return 200 OK with UP status JSON")
    void testGetSystemStatusReturnsUp() throws Exception {
        mockMvc.perform(get("/api/v1/status")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.applicationName").value("Mail Campaign Manager (MCM)"))
                .andExpect(jsonPath("$.environment").value("development"))
                .andExpect(jsonPath("$.version").value("1.0.0-SNAPSHOT"))
                .andExpect(jsonPath("$.serverTime").exists())
                .andExpect(jsonPath("$.uptimeMillis").isNumber());
    }
}
