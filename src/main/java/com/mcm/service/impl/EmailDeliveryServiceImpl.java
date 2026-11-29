package com.mcm.service.impl;

import com.mcm.entity.Attachment;
import com.mcm.entity.Campaign;
import com.mcm.entity.EmailLog;
import com.mcm.entity.Recipient;
import com.mcm.enums.RecipientStatus;
import com.mcm.repository.EmailLogRepository;
import com.mcm.repository.RecipientRepository;
import com.mcm.service.EmailDeliveryService;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class EmailDeliveryServiceImpl implements EmailDeliveryService {

    private static final Logger log = LoggerFactory.getLogger(EmailDeliveryServiceImpl.class);

    private final JavaMailSender mailSender;
    private final EmailLogRepository emailLogRepository;
    private final RecipientRepository recipientRepository;

    @Value("${spring.mail.username:mail.mails4mail@gmail.com}")
    private String defaultSenderEmail;

    public EmailDeliveryServiceImpl(
            JavaMailSender mailSender,
            EmailLogRepository emailLogRepository,
            RecipientRepository recipientRepository) {
        this.mailSender = mailSender;
        this.emailLogRepository = emailLogRepository;
        this.recipientRepository = recipientRepository;
    }

    @Override
    public boolean sendCampaignEmail(Campaign campaign, Recipient recipient, List<Attachment> attachments) {
        String recipientEmail = recipient.getEmail();
        log.info("Preparing delivery for Campaign ID: {}, Recipient: {}", campaign.getId(), recipientEmail);

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(defaultSenderEmail, "Mail Campaign Manager");
            helper.setTo(recipientEmail);

            // Personalize subject & body
            String subject = personalizeText(campaign.getSubject(), recipient);
            String bodyHtml = personalizeText(campaign.getBodyHtml(), recipient);

            helper.setSubject(subject);
            helper.setText(bodyHtml, true);

            // Attach files if any
            if (attachments != null) {
                for (Attachment att : attachments) {
                    if (att.getStoragePath() != null) {
                        File file = new File(att.getStoragePath());
                        if (file.exists() && file.isFile()) {
                            helper.addAttachment(att.getFileName(), new FileSystemResource(file));
                        }
                    }
                }
            }

            mailSender.send(message);

            // Update recipient status
            recipient.setStatus(RecipientStatus.SENT);
            recipient.setSentAt(LocalDateTime.now());
            recipient.setErrorMessage(null);
            recipientRepository.save(recipient);

            // Record success in Email Log
            EmailLog emailLog = EmailLog.builder()
                    .campaign(campaign)
                    .recipient(recipient)
                    .status("SENT")
                    .smtpResponseCode(250)
                    .attemptedAt(LocalDateTime.now())
                    .build();
            emailLogRepository.save(emailLog);

            log.info("Successfully delivered email to {}", recipientEmail);
            return true;

        } catch (Exception ex) {
            log.error("Failed to deliver email to {}: {}", recipientEmail, ex.getMessage());

            int retries = recipient.getRetryCount() + 1;
            recipient.setRetryCount(retries);
            recipient.setErrorMessage(truncate(ex.getMessage(), 900));

            if (retries >= 3) {
                recipient.setStatus(RecipientStatus.FAILED);
            } else {
                recipient.setStatus(RecipientStatus.PENDING); // ready for retry
            }
            recipientRepository.save(recipient);

            EmailLog emailLog = EmailLog.builder()
                    .campaign(campaign)
                    .recipient(recipient)
                    .status("FAILED")
                    .smtpResponseCode(500)
                    .errorMessage(truncate(ex.getMessage(), 950))
                    .attemptedAt(LocalDateTime.now())
                    .build();
            emailLogRepository.save(emailLog);

            return false;
        }
    }

    @Override
    public void sendDirectEmail(String to, String subject, String bodyHtml) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(defaultSenderEmail, "Mail Campaign Manager");
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(bodyHtml, true);
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed sending direct email to {}: {}", to, e.getMessage());
            throw new RuntimeException("Direct email sending failed: " + e.getMessage(), e);
        }
    }

    private String personalizeText(String template, Recipient recipient) {
        if (template == null) return "";
        String firstName = recipient.getFirstName() != null ? recipient.getFirstName() : "";
        String lastName = recipient.getLastName() != null ? recipient.getLastName() : "";
        String fullName = (firstName + " " + lastName).trim();
        if (fullName.isEmpty()) fullName = recipient.getEmail();

        return template
                .replace("{{firstName}}", firstName)
                .replace("{{lastName}}", lastName)
                .replace("{{name}}", fullName)
                .replace("{{email}}", recipient.getEmail());
    }

    private String truncate(String val, int maxLen) {
        if (val == null) return null;
        return val.length() > maxLen ? val.substring(0, maxLen) : val;
    }
}
