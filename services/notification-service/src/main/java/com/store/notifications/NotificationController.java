package com.store.notifications;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Сервис уведомлений: принимает уведомления о заказах,
 * пишет их в лог (docker compose logs) и хранит в памяти для просмотра.
 */
@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    private final List<Map<String, Object>> notifications = new CopyOnWriteArrayList<>();

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        Map<String, Object> notification = Map.of(
                "orderId", body.get("orderId"),
                "message", String.valueOf(body.get("message")),
                "sentAt", Instant.now().toString()
        );
        notifications.add(notification);
        // уведомление уходит в консольный лог контейнера
        log.info("NOTIFICATION orderId={} message={}", body.get("orderId"), body.get("message"));
        return ResponseEntity.status(HttpStatus.CREATED).body(notification);
    }

    @GetMapping
    public List<Map<String, Object>> getAll() {
        return notifications;
    }
}
