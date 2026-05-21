package com.store.convenience.dto;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
public class CartDTO {
    private String userId;
    private List<CartItemDTO> items;
    private BigDecimal totalAmount;
    private int totalItems;
}
