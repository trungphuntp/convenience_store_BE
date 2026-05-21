package com.store.convenience.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class ProductRequest {

    @NotNull(message = "Keyword is required")
    private String keyword;

    @NotNull(message = "Page number is required")
    @Min(value = 0, message = "Page number must be >= 0")
    private Integer pageNumber;

    @NotNull(message = "Page size is required")
    @Min(value = 1, message = "Page size must be >= 1")
    private Integer pageSize;

    // Optional
    private BigDecimal minPrice;
    private BigDecimal maxPrice;
    private Long categoryId;
}