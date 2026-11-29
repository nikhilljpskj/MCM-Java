package com.mcm.dto;

import com.mcm.enums.CampaignStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * ==============================================================================
 * CampaignStatusUpdateRequest (Request DTO)
 * ==============================================================================
 * Responsibility:
 * Data contract for changing campaign execution status (PAUSED, RESUMED, CANCELLED).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampaignStatusUpdateRequest {

    @NotNull(message = "New campaign status is required")
    private CampaignStatus status;

    private String reason;
}
