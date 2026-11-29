package com.mcm.repository;

import com.mcm.entity.EmailLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {
    List<EmailLog> findByCampaignId(Long campaignId);
    List<EmailLog> findByRecipientId(Long recipientId);
    long countByStatus(String status);
}
