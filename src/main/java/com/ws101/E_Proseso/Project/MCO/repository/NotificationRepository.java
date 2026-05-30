package com.ws101.E_Proseso.Project.MCO.repository;

import com.ws101.E_Proseso.Project.MCO.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Spring Data JPA repository for {@link Notification} entities.
 */
@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    /**
     * Returns all notifications for a resident ordered by creation date descending.
     *
     * @param userId the recipient's primary key
     * @return a list of notifications, newest first
     */
    List<Notification> findByRecipientIdOrderByCreatedAtDesc(Long userId);

    /**
     * Returns only unread notifications for a resident.
     * Used by {@code markAllRead()} to batch-update the read flag.
     *
     * @param userId the recipient's primary key
     * @return a list of unread notifications
     */
    List<Notification> findByRecipientIdAndReadFalse(Long userId);
}
