package com.store.convenience.service.imp;

import com.store.convenience.config.RabbitMQConfig;
import com.store.convenience.dto.NotificationMessage;
import com.store.convenience.service.NotificationProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationProducerImpl implements NotificationProducer {

    private final AmqpTemplate amqpTemplate;
    private final ObjectMapper objectMapper;

    @Override
    public void sendOrderNotification(String email, String fullName, String orderId) {
        send(RabbitMQConfig.ROUTING_KEY_ORDER, NotificationMessage.builder()
                .email(email)
                .fullName(fullName)
                .type("ORDER_CREATED")
                .referenceId(orderId)
                .build());
    }

    @Override
    public void sendRegisterNotification(String email, String fullName, String userId) {
        send(RabbitMQConfig.ROUTING_KEY_REGISTER, NotificationMessage.builder()
                .email(email)
                .fullName(fullName)
                .type("REGISTER_SUCCESS")
                .referenceId(userId)
                .build());
    }

    private void send(String routingKey, NotificationMessage message) {
        try {
            String json = objectMapper.writeValueAsString(message);
            amqpTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, routingKey, json);
            log.info("[RabbitMQ] Sent {} notification to {}", message.getType(), message.getEmail());
        } catch (AmqpException e) {
            log.error("[RabbitMQ] Failed to send {} notification: {}", message.getType(), e.getMessage());
        }
    }
}
