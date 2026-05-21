package com.store.convenience.service.imp;

import com.store.convenience.dto.CartDTO;
import com.store.convenience.dto.CartItemDTO;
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
import com.store.convenience.service.CartService;
import com.store.convenience.service.NotificationProducer;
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
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;
    private final CartService cartService;
    private final NotificationProducer notificationProducer;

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
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));
        return orderMapper.toDto(order);
    }

    // Dành cho admin tạo đơn thủ công
    @Override
    @Transactional
    public OrderResponseDto create(OrderRequest request) {
        User user = userRepository.findByIdAndActiveTrue(request.getUserId())
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        Map<Long, Product> productMap = productRepository
                .findAllById(request.getItems().stream().map(OrderItemRequest::getProductId).toList())
                .stream()
                .filter(Product::getActive)
                .collect(Collectors.toMap(Product::getId, p -> p));

        Order savedOrder = orderRepository.save(
                buildOrder(user, request.getItems().stream()
                        .map(i -> Map.entry(i.getProductId(), i.getQuantity()))
                        .toList(), productMap)
        );

        notificationProducer.sendOrderNotification(user.getEmail(), user.getFullName(), String.valueOf(savedOrder.getId()));
        return orderMapper.toDto(savedOrder);
    }

    // Người dùng checkout từ giỏ hàng
    @Override
    @Transactional
    public OrderResponseDto checkoutFromCart(String userId) {
        CartDTO cart = cartService.getCart(userId);
        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Giỏ hàng trống, không thể đặt hàng");
        }

        User user = userRepository.findByIdAndActiveTrue(userId)
                .orElseThrow(() -> new RuntimeException("Người dùng không tồn tại"));

        Map<Long, Product> productMap = productRepository
                .findAllById(cart.getItems().stream().map(CartItemDTO::getProductId).toList())
                .stream()
                .filter(Product::getActive)
                .collect(Collectors.toMap(Product::getId, p -> p));

        Order savedOrder = orderRepository.save(
                buildOrder(user, cart.getItems().stream()
                        .map(i -> Map.entry(i.getProductId(), i.getQuantity()))
                        .toList(), productMap)
        );

        // Xóa cart sau khi order đã được lưu thành công (trong cùng transaction)
        cartService.clearCart(userId);
        notificationProducer.sendOrderNotification(user.getEmail(), user.getFullName(), String.valueOf(savedOrder.getId()));
        return orderMapper.toDto(savedOrder);
    }

    @Override
    @Transactional
    public OrderResponseDto update(Long id, OrderUpdateRequest request) {
        Order order = orderRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));

        if (!order.getStatus().canTransitionTo(request.getStatus())) {
            throw new RuntimeException(
                    "Không thể chuyển trạng thái từ " + order.getStatus() + " sang " + request.getStatus()
            );
        }

        order.setStatus(request.getStatus());
        return orderMapper.toSummaryDto(order);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Order order = orderRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));
        order.setActive(false);
    }

    private Order buildOrder(User user, List<Map.Entry<Long, Integer>> items, Map<Long, Product> productMap) {
        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : items) {
            Product product = productMap.get(entry.getKey());
            if (product == null) {
                throw new RuntimeException("Sản phẩm không tồn tại: " + entry.getKey());
            }
            if (product.getStock() < entry.getValue()) {
                throw new RuntimeException("Tồn kho không đủ cho sản phẩm: " + product.getName());
            }

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(entry.getValue());
            item.setPrice(product.getPrice());
            orderItems.add(item);

            product.setStock(product.getStock() - entry.getValue());
            totalAmount = totalAmount.add(product.getPrice().multiply(BigDecimal.valueOf(entry.getValue())));
        }

        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatusEnums.PENDING);
        order.setActive(true);
        order.setItems(orderItems);
        orderItems.forEach(item -> item.setOrder(order));
        return order;
    }
}
