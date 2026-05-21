package com.store.convenience.service;

import com.store.convenience.dto.OrderResponseDto;
import com.store.convenience.request.OrderRequest;
import com.store.convenience.request.OrderUpdateRequest;

import java.util.List;

public interface OrderService {

    List<OrderResponseDto> getAll();

    OrderResponseDto getById(Long id);

    OrderResponseDto create(OrderRequest request);

    OrderResponseDto checkoutFromCart(String userId);

    OrderResponseDto update(Long id, OrderUpdateRequest request);

    void delete(Long id);

}
