package com.mcm.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mcm.dto.CampaignResponse;
import com.mcm.dto.CampaignStatusUpdateRequest;
import com.mcm.dto.CreateCampaignRequest;
import com.mcm.dto.UpdateCampaignRequest;
import com.mcm.enums.CampaignStatus;
import com.mcm.exception.ResourceNotFoundException;
import com.mcm.service.CampaignService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CampaignController.class)
@AutoConfigureMockMvc(addFilters = false)
class CampaignControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private CampaignService campaignService;

    @Test
    @DisplayName("POST /api/v1/campaigns should create campaign and return 201 Created")
    void testCreateCampaignSuccess() throws Exception {
        CreateCampaignRequest request = CreateCampaignRequest.builder()
                .name("Q4 Product Launch")
                .subject("Special Offer Inside")
                .bodyHtml("<h1>Welcome</h1>")
                .batchSize(100)
                .pauseDurationSeconds(10)
                .build();

        CampaignResponse response = CampaignResponse.builder()
                .id(1001L)
                .name(request.getName())
                .subject(request.getSubject())
                .bodyHtml(request.getBodyHtml())
                .status(CampaignStatus.DRAFT)
                .batchSize(100)
                .pauseDurationSeconds(10)
                .totalRecipients(0)
                .sentRecipients(0)
                .failedRecipients(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(campaignService.createCampaign(any(CreateCampaignRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").value(1001))
                .andExpect(jsonPath("$.name").value("Q4 Product Launch"))
                .andExpect(jsonPath("$.status").value("DRAFT"));
    }

    @Test
    @DisplayName("POST /api/v1/campaigns with invalid payload should return 400 Bad Request")
    void testCreateCampaignValidationFailure() throws Exception {
        CreateCampaignRequest invalidRequest = CreateCampaignRequest.builder()
                .name("") // Blank name
                .subject("Hi") // Too short
                .batchSize(0) // Below min 1
                .build();

        mockMvc.perform(post("/api/v1/campaigns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.subject").exists())
                .andExpect(jsonPath("$.fieldErrors.batchSize").exists());
    }

    @Test
    @DisplayName("GET /api/v1/campaigns should return list of campaigns")
    void testGetAllCampaigns() throws Exception {
        CampaignResponse c1 = CampaignResponse.builder()
                .id(1001L)
                .name("Campaign 1")
                .subject("Subject 1")
                .status(CampaignStatus.DRAFT)
                .build();

        when(campaignService.getAllCampaigns(null)).thenReturn(List.of(c1));

        mockMvc.perform(get("/api/v1/campaigns"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Campaign 1"));
    }

    @Test
    @DisplayName("GET /api/v1/campaigns/{id} should return 404 when campaign not found")
    void testGetCampaignNotFound() throws Exception {
        when(campaignService.getCampaignById(999L))
                .thenThrow(new ResourceNotFoundException("Campaign", 999L));

        mockMvc.perform(get("/api/v1/campaigns/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.statusCode").value(404))
                .andExpect(jsonPath("$.message").value("Campaign with ID 999 was not found"));
    }

    @Test
    @DisplayName("DELETE /api/v1/campaigns/{id} should return 204 No Content")
    void testDeleteCampaignSuccess() throws Exception {
        doNothing().when(campaignService).deleteCampaign(1001L);

        mockMvc.perform(delete("/api/v1/campaigns/1001"))
                .andExpect(status().isNoContent());

        verify(campaignService, times(1)).deleteCampaign(1001L);
    }
}
