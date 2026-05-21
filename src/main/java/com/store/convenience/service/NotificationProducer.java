package com.store.convenience.service;

public interface NotificationProducer {
    void sendOrderNotification(String email, String fullName, String orderId);
    void sendRegisterNotification(String email, String fullName, String userId);
}
