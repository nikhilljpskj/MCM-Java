package com.mcm.controller;

import com.mcm.dto.CampaignResponse;
import com.mcm.enums.CampaignStatus;
import com.mcm.service.CampaignService;
import com.mcm.service.DashboardService;
import com.mcm.service.RecipientService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest({CampaignViewController.class, AuthController.class, DashboardViewController.class})
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("Frontend View Controller Tests")
class CampaignViewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CampaignService campaignService;

    @MockBean
    private RecipientService recipientService;

    @MockBean
    private DashboardService dashboardService;

    @Test
    @DisplayName("GET /login should display login view")
    void testLoginPage() throws Exception {
        mockMvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("login"));
    }

    @Test
    @DisplayName("GET / should redirect to /dashboard")
    void testRootRedirect() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    @Test
    @DisplayName("GET /campaigns/{id} should display campaign-details view with models")
    void testCampaignDetailsPage() throws Exception {
        CampaignResponse response = CampaignResponse.builder()
                .id(1L)
                .name("Test Campaign")
                .subject("Test Subject")
                .status(CampaignStatus.DRAFT)
                .batchSize(50)
                .pauseDurationSeconds(5)
                .createdAt(LocalDateTime.now())
                .build();

        when(campaignService.getCampaignById(1L)).thenReturn(response);
        when(recipientService.getRecipientStats(1L)).thenReturn(Map.of("TOTAL", 10L, "PENDING", 10L, "QUEUED", 0L, "SENT", 0L, "FAILED", 0L));
        when(recipientService.getRecipientsByCampaign(eq(1L), any(), any())).thenReturn(new PageImpl<>(Collections.emptyList()));

        mockMvc.perform(get("/campaigns/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("campaign-details"))
                .andExpect(model().attributeExists("campaign"))
                .andExpect(model().attributeExists("recipientStats"))
                .andExpect(model().attributeExists("recipients"));
    }

    @Test
    @DisplayName("POST /campaigns/create should create campaign and redirect to details page")
    void testCreateCampaign() throws Exception {
        CampaignResponse created = CampaignResponse.builder()
                .id(2L)
                .name("New Campaign")
                .subject("New Subject")
                .build();

        when(campaignService.createCampaign(any())).thenReturn(created);

        mockMvc.perform(post("/campaigns/create")
                        .param("name", "New Campaign")
                        .param("subject", "New Subject")
                        .param("batchSize", "50")
                        .param("pauseDurationSeconds", "5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/campaigns/2"))
                .andExpect(flash().attributeExists("successMessage"));
    }
}
