package com.mcm.dto;

import java.util.List;

public record RecipientUploadResponse(
        Long campaignId,
        int totalRowsProcessed,
        int validRecipientsCount,
        int duplicatesSkipped,
        int invalidEmailsSkipped,
        String message
) {}
