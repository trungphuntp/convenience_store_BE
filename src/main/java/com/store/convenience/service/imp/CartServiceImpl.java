package com.store.convenience.service.imp;

import com.store.convenience.dto.CartDTO;
import com.store.convenience.dto.CartItemDTO;
import com.store.convenience.entity.Product;
import com.store.convenience.mapper.CartMapper;
import com.store.convenience.repository.ProductRepository;
import com.store.convenience.request.CartItemRequest;
import com.store.convenience.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final RedisTemplate<String, String> redisTemplate;
    private final ProductRepository productRepository;
    private final CartMapper cartMapper;
    private final ObjectMapper objectMapper;

    private static final String CART_KEY_PREFIX = "cart:";
    private static final long CART_TTL_DAYS = 7;

    @Override
    public CartDTO addToCart(String userId, CartItemRequest request) {
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));
        if (!product.getActive()) {
            throw new RuntimeException("Sản phẩm không còn hoạt động");
        }

        Map<Long, Integer> cart = loadCartFromRedis(userId);
        int newQty = cart.getOrDefault(request.getProductId(), 0) + request.getQuantity();
        if (newQty > product.getStock()) {
            throw new RuntimeException("Số lượng vượt quá tồn kho hiện có (" + product.getStock() + ")");
        }

        cart.put(request.getProductId(), newQty);
        persistCartToRedis(userId, cart);
        return buildCartDTO(userId, cart);
    }

    @Override
    public CartDTO getCart(String userId) {
        return buildCartDTO(userId, loadCartFromRedis(userId));
    }

    @Override
    public CartDTO updateItemQuantity(String userId, Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Sản phẩm không tồn tại"));
        if (quantity > product.getStock()) {
            throw new RuntimeException("Số lượng vượt quá tồn kho hiện có (" + product.getStock() + ")");
        }

        Map<Long, Integer> cart = loadCartFromRedis(userId);
        if (!cart.containsKey(productId)) {
            throw new RuntimeException("Sản phẩm không có trong giỏ hàng");
        }

        cart.put(productId, quantity);
        persistCartToRedis(userId, cart);
        return buildCartDTO(userId, cart);
    }

    @Override
    public void removeItem(String userId, Long productId) {
        Map<Long, Integer> cart = loadCartFromRedis(userId);
        cart.remove(productId);
        persistCartToRedis(userId, cart);
    }

    @Override
    public void clearCart(String userId) {
        redisTemplate.delete(CART_KEY_PREFIX + userId);
    }

    private Map<Long, Integer> loadCartFromRedis(String userId) {
        String json = redisTemplate.opsForValue().get(CART_KEY_PREFIX + userId);
        if (json == null) return new LinkedHashMap<>();
        try {
            return objectMapper.readValue(json, new TypeReference<LinkedHashMap<Long, Integer>>() {});
        } catch (Exception e) {
            return new LinkedHashMap<>();
        }
    }

    private void persistCartToRedis(String userId, Map<Long, Integer> cart) {
        try {
            String json = objectMapper.writeValueAsString(cart);
            redisTemplate.opsForValue().set(CART_KEY_PREFIX + userId, json, CART_TTL_DAYS, TimeUnit.DAYS);
        } catch (Exception e) {
            throw new RuntimeException("Không thể lưu giỏ hàng");
        }
    }

    private CartDTO buildCartDTO(String userId, Map<Long, Integer> cartMap) {
        if (cartMap.isEmpty()) {
            return CartDTO.builder()
                    .userId(userId)
                    .items(Collections.emptyList())
                    .totalAmount(BigDecimal.ZERO)
                    .totalItems(0)
                    .build();
        }

        List<Product> products = productRepository.findAllById(cartMap.keySet());
        Map<Long, Product> productLookup = products.stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        List<CartItemDTO> items = cartMap.entrySet().stream()
                .filter(e -> productLookup.containsKey(e.getKey()))
                .map(e -> cartMapper.toDto(productLookup.get(e.getKey()), e.getValue()))
                .collect(Collectors.toList());

        BigDecimal total = items.stream()
                .map(CartItemDTO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartDTO.builder()
                .userId(userId)
                .items(items)
                .totalAmount(total)
                .totalItems(items.size())
                .build();
    }
}
