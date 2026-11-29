package com.mcm.queue;

import com.mcm.config.RedisConfig;
import com.mcm.dto.EmailJobMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Producer that enqueues email dispatch jobs.
 * Supports Redis List queue (LPUSH) with fallback to an in-memory BlockingQueue
 * if Redis is unreachable in local/test environments.
 */
@Component
public class EmailJobProducer {

    private static final Logger log = LoggerFactory.getLogger(EmailJobProducer.class);

    private final RedisTemplate<String, Object> redisTemplate;
    // Resilient fallback queue when Redis is temporarily offline
    private final BlockingQueue<EmailJobMessage> fallbackQueue = new LinkedBlockingQueue<>(5000);

    public EmailJobProducer(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void enqueueJob(Long campaignId, Long recipientId) {
        EmailJobMessage job = new EmailJobMessage(campaignId, recipientId, 1, LocalDateTime.now());
        try {
            redisTemplate.opsForList().rightPush(RedisConfig.EMAIL_QUEUE_KEY, job);
            log.info("Pushed email job to Redis queue: campaign={}, recipient={}", campaignId, recipientId);
        } catch (Exception e) {
            log.warn("Redis unavailable ({}), routing job to fallback in-memory queue: campaign={}, recipient={}",
                    e.getMessage(), campaignId, recipientId);
            fallbackQueue.offer(job);
        }
    }

    public EmailJobMessage pollFallback() {
        return fallbackQueue.poll();
    }
}
