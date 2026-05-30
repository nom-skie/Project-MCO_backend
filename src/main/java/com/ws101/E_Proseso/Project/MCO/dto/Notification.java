package com.ws101.E_Proseso.Project.MCO.dto;

import java.time.LocalDateTime;

/**
 * Response record for {@code GET /api/notifications}.
 * Maps to the notification row structure consumed by notifications.html.
 *
 * @param id        internal primary key
 * @param icon      emoji icon displayed in the notification panel
 * @param title     short notification title
 * @param body      full notification body text
 * @param link      deep-link path (e.g. {@code "request-detail.html?ref=EP-2026-0041"})
 * @param read      {@code true} if the resident has already viewed this notification
 * @param createdAt timestamp when the notification was generated
 */
public record Notification(
        Long          id,
        String        icon,
        String        title,
        String        body,
        String        link,
        boolean       read,
        LocalDateTime createdAt
) {}
