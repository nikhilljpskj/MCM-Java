package com.mcm.dto;

import com.mcm.enums.CampaignStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * ==============================================================================
 * CampaignResponse (Response DTO)
 * ==============================================================================
 * Responsibility:
 * Represents the clean JSON payload returned to API clients.
 * In accordance with enterprise clean architecture, entities are never directly
 * exposed to HTTP clients; DTOs decouple internal database structure from public API contracts.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CampaignResponse {

    private Long id;
    private String name;
    private String subject;
    private String bodyHtml;
    private CampaignStatus status;
    private Integer batchSize;
    private Integer pauseDurationSeconds;
    private Integer totalRecipients;
    private Integer sentRecipients;
    private Integer failedRecipients;
    private LocalDateTime scheduledAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
