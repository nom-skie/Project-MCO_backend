package com.ws101.E_Proseso.Project.MCO.controller;

import com.ws101.E_Proseso.Project.MCO.dto.Notification;
import com.ws101.E_Proseso.Project.MCO.model.User;
import com.ws101.E_Proseso.Project.MCO.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoints for the in-app notification panel.
 *
 * <ul>
 *   <li>{@code GET  /api/notifications}          → {@code renderNotifs()} in notifications.html</li>
 *   <li>{@code PUT  /api/notifications/{id}/read} → {@code markRead()} in app.js</li>
 *   <li>{@code PUT  /api/notifications/read-all}  → {@code markAllRead()} in app.js</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Returns all notifications for the authenticated resident, newest first.
     *
     * @param currentUser the authenticated resident
     * @return 200 OK with the resident's list of {@link Notification} records
     */
    @GetMapping
    public ResponseEntity<List<Notification>> getNotifications(
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(notificationService.getForUser(currentUser.getId()));
    }

    /**
     * Marks a single notification as read for the authenticated resident.
     *
     * @param id          the notification primary key from the URL path
     * @param currentUser the authenticated resident (used to enforce ownership)
     * @return 204 No Content on success
     */
    @PutMapping("/{id}/read")
    public ResponseEntity<Void> markRead(
            @PathVariable Long id,
            @AuthenticationPrincipal User currentUser) {
        notificationService.markRead(id, currentUser.getId());
        return ResponseEntity.noContent().build();
    }

    /**
     * Marks all of the authenticated resident's notifications as read in bulk.
     *
     * @param currentUser the authenticated resident
     * @return 204 No Content on success
     */
    @PutMapping("/read-all")
    public ResponseEntity<Void> markAllRead(
            @AuthenticationPrincipal User currentUser) {
        notificationService.markAllRead(currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}
