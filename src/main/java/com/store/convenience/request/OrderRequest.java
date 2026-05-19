package com.store.convenience.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class OrderRequest {

    @NotBlank
    private String userId;

    @NotNull
    @NotEmpty
    @Valid
    private List<OrderItemRequest> items;
}
