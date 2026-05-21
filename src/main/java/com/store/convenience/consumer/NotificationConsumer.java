package com.store.convenience.consumer;

import com.store.convenience.config.RabbitMQConfig;
import com.store.convenience.dto.NotificationMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumer {

    private final ObjectMapper objectMapper;

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void handleNotification(String json) {
        try {
            NotificationMessage message = objectMapper.readValue(json, NotificationMessage.class);
            switch (message.getType()) {
                case "ORDER_CREATED"    -> handleOrderCreated(message);
                case "REGISTER_SUCCESS" -> handleRegisterSuccess(message);
                default -> log.warn("[Consumer] Unknown notification type: {}", message.getType());
            }
        } catch (Exception e) {
            log.error("[Consumer] Failed to parse notification message: {}", e.getMessage());
        }
    }

    private void handleOrderCreated(NotificationMessage message) {
        // TODO: tích hợp email service (SendGrid, JavaMailSender…)
        log.info("[Consumer] Gửi email xác nhận đơn hàng #{} đến {} ({})",
                message.getReferenceId(), message.getFullName(), message.getEmail());
    }

    private void handleRegisterSuccess(NotificationMessage message) {
        // TODO: tích hợp email service (SendGrid, JavaMailSender…)
        log.info("[Consumer] Gửi email chào mừng đến {} ({})",
                message.getFullName(), message.getEmail());
    }
}
