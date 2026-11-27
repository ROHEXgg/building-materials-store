package com.store.orders;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;

/**
 * HTTP-клиент к notification-service: отправляет уведомление о заказе.
 * Ошибка уведомления не отменяет заказ — только пишется в лог.
 */
@Component
public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    private final RestClient restClient;

    public NotificationClient(@Value("${notification.url:http://localhost:8083}") String notificationUrl) {
        this.restClient = RestClient.builder().baseUrl(notificationUrl).build();
    }

    public void sendOrderNotification(long orderId, String message) {
        try {
            restClient.post()
                    .uri("/notifications")
                    .body(Map.of("orderId", orderId, "message", message))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            log.warn("Не удалось отправить уведомление о заказе {}: {}", orderId, e.getMessage());
        }
    }
}
