package com.mcm.dto;

import java.io.Serializable;
import java.time.LocalDateTime;

public record EmailJobMessage(
        Long campaignId,
        Long recipientId,
        int attempt,
        LocalDateTime enqueuedAt
) implements Serializable {}
