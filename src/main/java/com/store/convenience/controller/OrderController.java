package com.store.convenience.controller;

import com.store.convenience.config.CustomUserDetails;
import com.store.convenience.dto.BaseResponseDto;
import com.store.convenience.request.OrderRequest;
import com.store.convenience.request.OrderUpdateRequest;
import com.store.convenience.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // ── User endpoints ────────────────────────────────────────────────────────

    @PostMapping("/checkout")
    public ResponseEntity<BaseResponseDto> checkout(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(
                BaseResponseDto.success(
                        orderService.checkoutFromCart(userDetails.getUserId()),
                        "Đặt hàng thành công"
                )
        );
    }

    // ── Admin endpoints ───────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<BaseResponseDto> getAll() {
        return ResponseEntity.ok(
                BaseResponseDto.success(orderService.getAll(), "Lấy danh sách đơn hàng thành công")
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(
                BaseResponseDto.success(orderService.getById(id), "Lấy thông tin đơn hàng thành công")
        );
    }

    @PostMapping
    public ResponseEntity<BaseResponseDto> create(@Valid @RequestBody OrderRequest request) {
        return ResponseEntity.ok(
                BaseResponseDto.success(orderService.create(request), "Tạo đơn hàng thành công")
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<BaseResponseDto> update(@PathVariable Long id,
                                                   @Valid @RequestBody OrderUpdateRequest request) {
        return ResponseEntity.ok(
                BaseResponseDto.success(orderService.update(id, request), "Cập nhật đơn hàng thành công")
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponseDto> delete(@PathVariable Long id) {
        orderService.delete(id);
        return ResponseEntity.ok(BaseResponseDto.success(null, "Xóa đơn hàng thành công"));
    }
}
