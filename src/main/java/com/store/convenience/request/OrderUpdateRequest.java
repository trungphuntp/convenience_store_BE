package com.store.convenience.request;

import com.store.convenience.enums.OrderStatusEnums;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OrderUpdateRequest {

    @NotNull
    private OrderStatusEnums status;
}
