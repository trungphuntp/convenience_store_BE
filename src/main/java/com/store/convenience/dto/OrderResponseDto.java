package com.store.convenience.dto;

import com.store.convenience.enums.OrderStatusEnums;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Builder
public class OrderResponseDto {
    private Long id;
    private String userId;
    private String userName;
    private BigDecimal totalAmount;
    private OrderStatusEnums status;
    private LocalDateTime createdAt;
    private List<OrderItemResponseDto> items;
}
