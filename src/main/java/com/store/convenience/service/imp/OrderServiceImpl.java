package com.store.convenience.service.imp;

import com.store.convenience.dto.OrderResponseDto;
import com.store.convenience.entity.Order;
import com.store.convenience.entity.OrderItem;
import com.store.convenience.entity.Product;
import com.store.convenience.entity.User;
import com.store.convenience.enums.OrderStatusEnums;
import com.store.convenience.mapper.OrderMapper;
import com.store.convenience.repository.OrderRepository;
import com.store.convenience.repository.ProductRepository;
import com.store.convenience.repository.UserRepository;
import com.store.convenience.request.OrderItemRequest;
import com.store.convenience.request.OrderRequest;
import com.store.convenience.request.OrderUpdateRequest;
import com.store.convenience.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponseDto> getAll() {
        return orderRepository.findAllByActiveTrue()
                .stream()
                .map(orderMapper::toSummaryDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponseDto getById(Long id) {
        Order order = orderRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return orderMapper.toDto(order);
    }

    @Override
    public OrderResponseDto create(OrderRequest request) {
        User user = userRepository.findByIdAndActiveTrue(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Load tất cả products trong 1 query để tránh N+1
        List<Long> productIds = request.getItems().stream()
                .map(OrderItemRequest::getProductId)
                .toList();

        Map<Long, Product> productMap = productRepository.findAllById(productIds)
                .stream()
                .filter(Product::getActive)
                .collect(Collectors.toMap(Product::getId, p -> p));

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (OrderItemRequest itemReq : request.getItems()) {
            Product product = productMap.get(itemReq.getProductId());
            if (product == null) {
                throw new RuntimeException("Product not found: " + itemReq.getProductId());
            }
            if (product.getStock() < itemReq.getQuantity()) {
                throw new RuntimeException("Insufficient stock for: " + product.getName());
            }

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemReq.getQuantity());
            item.setPrice(product.getPrice());
            orderItems.add(item);

            // Trừ tồn kho ngay trong cùng transaction (atomic)
            product.setStock(product.getStock() - itemReq.getQuantity());
            totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(itemReq.getQuantity())));
        }

        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatusEnums.CREATED);
        order.setItems(orderItems);
        orderItems.forEach(item -> item.setOrder(order));

        return orderMapper.toDto(orderRepository.save(order));
    }

    @Override
    public OrderResponseDto update(Long id, OrderUpdateRequest request) {
        Order order = orderRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getStatus().canTransitionTo(request.getStatus())) {
            throw new RuntimeException(
                    "Không thể chuyển trạng thái từ " + order.getStatus() + " sang " + request.getStatus()
            );
        }

        order.setStatus(request.getStatus());
        return orderMapper.toSummaryDto(order);
    }

    @Override
    public void delete(Long id) {
        Order order = orderRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setActive(false);
    }
}
