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
 * CreateCampaignRequest (Request DTO)
 * ==============================================================================
 * Responsibility:
 * Data contract for creating a new mail campaign via POST /api/v1/campaigns.
 *
 * Laravel Equivalent:
 * Equivalent to a Laravel FormRequest:
 *   public function rules(): array {
 *       return [
 *           'name' => 'required|string|min:3|max:150',
 *           'subject' => 'required|string|min:3|max:255',
 *           'batchSize' => 'nullable|integer|min:1|max:1000',
 *           'pauseDurationSeconds' => 'nullable|integer|min:0|max:3600'
 *       ];
 *   }
 *
 * Jakarta Validation Annotations:
 * @NotBlank: Ensures value is not null and trimmed length is > 0.
 * @Size: Enforces minimum and maximum string length boundaries.
 * @Min / @Max: Enforces numeric limits.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCampaignRequest {

    @NotBlank(message = "Campaign name is required and cannot be blank")
    @Size(min = 3, max = 150, message = "Campaign name must be between 3 and 150 characters")
    private String name;

    @NotBlank(message = "Email subject line is required")
    @Size(min = 3, max = 255, message = "Email subject must be between 3 and 255 characters")
    private String subject;

    @Size(max = 10000, message = "Email body cannot exceed 10000 characters")
    private String bodyHtml;

    @Min(value = 1, message = "Batch size must be at least 1 recipient per batch")
    @Max(value = 1000, message = "Batch size cannot exceed 1000 recipients per batch")
    @Builder.Default
    private Integer batchSize = 50;

    @Min(value = 0, message = "Pause duration cannot be negative")
    @Max(value = 3600, message = "Pause duration cannot exceed 3600 seconds (1 hour)")
    @Builder.Default
    private Integer pauseDurationSeconds = 5;

    private LocalDateTime scheduledAt;
}
