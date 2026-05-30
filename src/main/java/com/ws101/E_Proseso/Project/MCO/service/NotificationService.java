package com.ws101.E_Proseso.Project.MCO.service;

import com.ws101.E_Proseso.Project.MCO.dto.Notification;
import com.ws101.E_Proseso.Project.MCO.model.User;
import com.ws101.E_Proseso.Project.MCO.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Creates and retrieves in-app notifications.
 *
 * <p>Note: Both a {@code Notification} DTO record (in the {@code dto} package) and a
 * {@link com.ws101.E_Proseso.Project.MCO.model.Notification} JPA entity exist.
 * This service explicitly uses the fully-qualified entity class name where necessary
 * to resolve the ambiguity.</p>
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    /**
     * Creates and persists a notification for a resident.
     *
     * @param recipient the user who will receive the notification
     * @param icon      the emoji icon to display (e.g. {@code "📅"})
     * @param title     the short notification title
     * @param body      the full notification body text
     * @param link      the deep-link path (e.g. {@code "request-detail.html?ref=EP-2026-0041"})
     */
    @Transactional
    public void createNotification(User recipient, String icon,
                                   String title, String body, String link) {
        com.ws101.E_Proseso.Project.MCO.model.Notification entity =
                com.ws101.E_Proseso.Project.MCO.model.Notification.builder()
                        .recipient(recipient)
                        .icon(icon).title(title).body(body).link(link)
                        .build();
        notificationRepository.save(entity);
    }

    /**
     * Returns all notifications for a resident, newest first.
     *
     * @param userId the recipient's primary key
     * @return a list of {@link Notification} DTO records
     */
    @Transactional(readOnly = true)
    public List<Notification> getForUser(Long userId) {
        return notificationRepository
                .findByRecipientIdOrderByCreatedAtDesc(userId)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    /**
     * Marks a single notification as read.
     * No-ops if the notification does not belong to the requesting user.
     *
     * @param notifId the notification primary key
     * @param userId  the requesting user's primary key (ownership check)
     */
    @Transactional
    public void markRead(Long notifId, Long userId) {
        notificationRepository.findById(notifId).ifPresent(entity -> {
            if (entity.getRecipient().getId().equals(userId)) {
                entity.setRead(true);
                notificationRepository.save(entity);
            }
        });
    }

    /**
     * Marks all of a resident's notifications as read in a single batch operation.
     *
     * @param userId the resident's primary key
     */
    @Transactional
    public void markAllRead(Long userId) {
        List<com.ws101.E_Proseso.Project.MCO.model.Notification> unread =
                notificationRepository.findByRecipientIdAndReadFalse(userId);
        unread.forEach(entity -> entity.setRead(true));
        notificationRepository.saveAll(unread);
    }

    /**
     * Maps a {@link com.ws101.E_Proseso.Project.MCO.model.Notification} entity
     * to its corresponding {@link Notification} DTO record.
     *
     * @param n the notification entity
     * @return the populated DTO record
     */
    private Notification toDto(com.ws101.E_Proseso.Project.MCO.model.Notification n) {
        return new Notification(n.getId(), n.getIcon(), n.getTitle(),
                n.getBody(), n.getLink(), n.isRead(), n.getCreatedAt());
    }
}
