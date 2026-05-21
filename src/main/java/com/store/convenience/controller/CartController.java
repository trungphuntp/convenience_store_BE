package com.store.convenience.controller;

import com.store.convenience.config.CustomUserDetails;
import com.store.convenience.dto.BaseResponseDto;
import com.store.convenience.request.CartItemRequest;
import com.store.convenience.request.CartUpdateRequest;
import com.store.convenience.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;


    @GetMapping("/carttest")
    public ResponseEntity<BaseResponseDto> test(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(
                BaseResponseDto.error( "Thêm vào giỏ hàng thành công", HttpStatus.NOT_FOUND)
        );
    }

    @GetMapping
    public ResponseEntity<BaseResponseDto> getCart(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(
                BaseResponseDto.success(cartService.getCart(userDetails.getUserId()), "Lấy giỏ hàng thành công")
        );
    }

    @PostMapping("/items")
    public ResponseEntity<BaseResponseDto> addItem(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CartItemRequest request) {
        return ResponseEntity.ok(
                BaseResponseDto.success(cartService.addToCart(userDetails.getUserId(), request), "Thêm vào giỏ hàng thành công")
        );
    }

    @PutMapping("/items/{productId}")
    public ResponseEntity<BaseResponseDto> updateItem(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long productId,
            @Valid @RequestBody CartUpdateRequest request) {
        return ResponseEntity.ok(
                BaseResponseDto.success(
                        cartService.updateItemQuantity(userDetails.getUserId(), productId, request.getQuantity()),
                        "Cập nhật giỏ hàng thành công"
                )
        );
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<BaseResponseDto> removeItem(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable Long productId) {
        cartService.removeItem(userDetails.getUserId(), productId);
        return ResponseEntity.ok(BaseResponseDto.success(null, "Xóa sản phẩm khỏi giỏ hàng thành công"));
    }

    @DeleteMapping
    public ResponseEntity<BaseResponseDto> clearCart(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        cartService.clearCart(userDetails.getUserId());
        return ResponseEntity.ok(BaseResponseDto.success(null, "Xóa giỏ hàng thành công"));
    }
}
