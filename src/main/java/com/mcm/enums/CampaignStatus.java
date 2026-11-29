package com.mcm.enums;

/**
 * ==============================================================================
 * CampaignStatus
 * ==============================================================================
 * Responsibility:
 * Represents the lifecycle stages of an email campaign in MCM.
 *
 * Laravel Equivalent:
 * In PHP 8.1+, this is equivalent to:
 *   enum CampaignStatus: string {
 *       case DRAFT = 'DRAFT';
 *       case SCHEDULED = 'SCHEDULED';
 *       case RUNNING = 'RUNNING';
 *       case PAUSED = 'PAUSED';
 *       case COMPLETED = 'COMPLETED';
 *       case CANCELLED = 'CANCELLED';
 *   }
 *
 * In Java, Enums are full-fledged typesafe objects with built-in methods
 * like name(), ordinal(), and valueOf(), preventing invalid status transitions.
 */
public enum CampaignStatus {
    DRAFT,
    SCHEDULED,
    RUNNING,
    PAUSED,
    COMPLETED,
    CANCELLED
}
