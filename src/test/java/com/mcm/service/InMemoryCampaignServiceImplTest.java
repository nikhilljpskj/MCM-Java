package com.mcm.service;

import com.mcm.dto.CampaignResponse;
import com.mcm.dto.CampaignStatusUpdateRequest;
import com.mcm.dto.CreateCampaignRequest;
import com.mcm.dto.UpdateCampaignRequest;
import com.mcm.enums.CampaignStatus;
import com.mcm.exception.ResourceNotFoundException;
import com.mcm.service.impl.InMemoryCampaignServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryCampaignServiceImplTest {

    private InMemoryCampaignServiceImpl campaignService;

    @BeforeEach
    void setUp() {
        campaignService = new InMemoryCampaignServiceImpl();
    }

    @Test
    @DisplayName("Should create campaign with DRAFT status and default batch size")
    void testCreateCampaign() {
        CreateCampaignRequest request = CreateCampaignRequest.builder()
                .name("Black Friday Sale")
                .subject("Huge discounts today!")
                .bodyHtml("<p>Promo</p>")
                .batchSize(100)
                .pauseDurationSeconds(10)
                .build();

        CampaignResponse response = campaignService.createCampaign(request);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isGreaterThanOrEqualTo(1001L);
        assertThat(response.getName()).isEqualTo("Black Friday Sale");
        assertThat(response.getStatus()).isEqualTo(CampaignStatus.DRAFT);
        assertThat(response.getBatchSize()).isEqualTo(100);
    }

    @Test
    @DisplayName("Should update status from DRAFT to SCHEDULED")
    void testUpdateStatus() {
        CreateCampaignRequest request = CreateCampaignRequest.builder()
                .name("Winter Promo")
                .subject("Winter Deals")
                .build();

        CampaignResponse created = campaignService.createCampaign(request);

        CampaignStatusUpdateRequest statusUpdate = CampaignStatusUpdateRequest.builder()
                .status(CampaignStatus.SCHEDULED)
                .reason("Approved by marketing")
                .build();

        CampaignResponse updated = campaignService.updateCampaignStatus(created.getId(), statusUpdate);

        assertThat(updated.getStatus()).isEqualTo(CampaignStatus.SCHEDULED);
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when campaign does not exist")
    void testGetNonExistentCampaign() {
        assertThatThrownBy(() -> campaignService.getCampaignById(9999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("9999");
    }

    @Test
    @DisplayName("Should delete campaign successfully")
    void testDeleteCampaign() {
        CreateCampaignRequest request = CreateCampaignRequest.builder()
                .name("To Delete")
                .subject("Delete me")
                .build();

        CampaignResponse created = campaignService.createCampaign(request);
        campaignService.deleteCampaign(created.getId());

        assertThatThrownBy(() -> campaignService.getCampaignById(created.getId()))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
