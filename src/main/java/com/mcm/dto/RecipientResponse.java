package com.mcm.dto;

import com.mcm.enums.RecipientStatus;
import java.time.LocalDateTime;

public record RecipientResponse(
        Long id,
        Long campaignId,
        String email,
        String firstName,
        String lastName,
        RecipientStatus status,
        int retryCount,
        String errorMessage,
        LocalDateTime sentAt,
        LocalDateTime createdAt
) {}
