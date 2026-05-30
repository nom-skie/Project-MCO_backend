package com.ws101.E_Proseso.Project.MCO.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * JPA Entity for an in-app notification delivered to a resident.
 *
 * <p>Notifications are generated server-side when a request status changes
 * (e.g. PENDING → APPROVED triggers a "Request approved" notification).
 * The frontend polls {@code GET /api/notifications} to populate notifications.html.</p>
 */
@Entity
@Table(
        name = "notifications",
        indexes = {
                // Optimises the common query: unread notifications for a specific user
                @Index(columnList = "user_id, is_read", name = "idx_notif_user_read")
        }
)
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User recipient;

    /** Emoji icon displayed in notifications.html — e.g. {@code "📦"}, {@code "✅"}, {@code "📅"}. */
    @Column(length = 10)
    private String icon;

    /** Short notification title — e.g. {@code "Document ready for pickup"}. */
    @Column(nullable = false, length = 150)
    private String title;

    /** Full notification body text. */
    @Column(columnDefinition = "TEXT")
    private String body;

    /**
     * Deep-link path for the notification.
     * e.g. {@code "request-detail.html?ref=EP-2026-0041"}.
     * The frontend prepends the base URL when constructing the anchor href.
     */
    @Column(length = 255)
    private String link;

    /**
     * Read status. Updated via {@code PUT /api/notifications/{id}/read}
     * or bulk {@code PUT /api/notifications/read-all}.
     */
    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private boolean read = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    private void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}
