package com.store.convenience.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationMessage {
    private String email;
    private String fullName;
    private String type;        // "ORDER_CREATED" | "REGISTER_SUCCESS"
    private String referenceId; // orderId hoặc userId
}
