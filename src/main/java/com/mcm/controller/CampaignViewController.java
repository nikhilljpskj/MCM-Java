package com.mcm.controller;

import com.mcm.dto.CampaignResponse;
import com.mcm.dto.CampaignStatusUpdateRequest;
import com.mcm.dto.CreateCampaignRequest;
import com.mcm.dto.RecipientResponse;
import com.mcm.dto.RecipientUploadResponse;
import com.mcm.enums.CampaignStatus;
import com.mcm.enums.RecipientStatus;
import com.mcm.service.CampaignService;
import com.mcm.service.RecipientService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/campaigns")
public class CampaignViewController {

    private final CampaignService campaignService;
    private final RecipientService recipientService;

    public CampaignViewController(CampaignService campaignService, RecipientService recipientService) {
        this.campaignService = campaignService;
        this.recipientService = recipientService;
    }

    @PostMapping("/create")
    public String createCampaign(
            @ModelAttribute CreateCampaignRequest request,
            RedirectAttributes redirectAttributes) {
        try {
            CampaignResponse created = campaignService.createCampaign(request);
            redirectAttributes.addFlashAttribute("successMessage", "Campaign '" + created.getName() + "' created successfully!");
            return "redirect:/campaigns/" + created.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to create campaign: " + e.getMessage());
            return "redirect:/dashboard";
        }
    }

    @GetMapping("/{id}")
    public String viewCampaignDetails(
            @PathVariable Long id,
            @RequestParam(required = false) RecipientStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Model model) {
        CampaignResponse campaign = campaignService.getCampaignById(id);
        Map<String, Long> recipientStats = recipientService.getRecipientStats(id);
        Page<RecipientResponse> recipients = recipientService.getRecipientsByCampaign(
                id, status, PageRequest.of(page, size, Sort.by("id").ascending()));

        model.addAttribute("campaign", campaign);
        model.addAttribute("recipientStats", recipientStats);
        model.addAttribute("recipients", recipients);
        model.addAttribute("currentStatusFilter", status);

        return "campaign-details";
    }

    @PostMapping("/{id}/recipients/upload")
    public String uploadRecipients(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            RedirectAttributes redirectAttributes) {
        try {
            RecipientUploadResponse response = recipientService.uploadRecipients(id, file);
            redirectAttributes.addFlashAttribute("successMessage",
                    String.format("Imported %d valid recipients (Skipped: %d duplicates, %d invalid).",
                            response.validRecipientsCount(), response.duplicatesSkipped(), response.invalidEmailsSkipped()));
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error uploading recipients: " + e.getMessage());
        }
        return "redirect:/campaigns/" + id;
    }

    @PostMapping("/{id}/template/docx")
    public String uploadDocxTemplate(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            RedirectAttributes redirectAttributes) {
        try {
            campaignService.uploadDocxTemplate(id, file);
            redirectAttributes.addFlashAttribute("successMessage", "DOCX email body template extracted and saved successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error processing DOCX template: " + e.getMessage());
        }
        return "redirect:/campaigns/" + id;
    }

    @PostMapping("/{id}/status")
    public String updateStatus(
            @PathVariable Long id,
            @RequestParam("status") CampaignStatus status,
            @RequestParam(value = "reason", defaultValue = "Action triggered via Admin Console") String reason,
            RedirectAttributes redirectAttributes) {
        try {
            CampaignStatusUpdateRequest req = new CampaignStatusUpdateRequest(status, reason);
            campaignService.updateCampaignStatus(id, req);
            redirectAttributes.addFlashAttribute("successMessage", "Campaign status successfully updated to " + status + ".");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update status: " + e.getMessage());
        }
        return "redirect:/campaigns/" + id;
    }

    @PostMapping("/{id}/retry-failed")
    public String retryFailed(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            recipientService.resetFailedRecipients(id);
            redirectAttributes.addFlashAttribute("successMessage", "Failed recipients have been reset to PENDING for re-dispatch.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error resetting failed recipients: " + e.getMessage());
        }
        return "redirect:/campaigns/" + id;
    }
}
