package com.mcm.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * ==============================================================================
 * UpdateCampaignRequest (Request DTO)
 * ==============================================================================
 * Responsibility:
 * Data contract for full updates to existing campaigns via PUT /api/v1/campaigns/{id}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateCampaignRequest {

    @NotBlank(message = "Campaign name is required")
    @Size(min = 3, max = 150, message = "Campaign name must be between 3 and 150 characters")
    private String name;

    @NotBlank(message = "Email subject line is required")
    @Size(min = 3, max = 255, message = "Email subject must be between 3 and 255 characters")
    private String subject;

    @Size(max = 10000, message = "Email body cannot exceed 10000 characters")
    private String bodyHtml;

    @Min(value = 1, message = "Batch size must be at least 1")
    @Max(value = 1000, message = "Batch size cannot exceed 1000")
    private Integer batchSize;

    @Min(value = 0, message = "Pause duration cannot be negative")
    @Max(value = 3600, message = "Pause duration cannot exceed 3600 seconds")
    private Integer pauseDurationSeconds;

    private LocalDateTime scheduledAt;
}
