package com.store.convenience.controller;

import com.store.convenience.dto.BaseResponseDto;
import com.store.convenience.dto.ProductResponseDto;
import com.store.convenience.request.ProductRequest;
import com.store.convenience.request.ProductRequestDto;
import com.store.convenience.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * ADMIN – Tạo sản phẩm mới
     */
    @PostMapping
    public ResponseEntity<BaseResponseDto> create(
            @Valid @RequestBody ProductRequestDto dto
    ) {
        ProductResponseDto result = productService.create(dto);
        return ResponseEntity.ok(
                BaseResponseDto.success(result, "Tạo sản phẩm thành công")
        );
    }

    /**
     * ADMIN – Cập nhật sản phẩm
     */
    @PutMapping("/{id}")
    public ResponseEntity<BaseResponseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequestDto dto
    ) {
        ProductResponseDto result = productService.update(id, dto);
        return ResponseEntity.ok(
                BaseResponseDto.success(result, "Cập nhật sản phẩm thành công")
        );
    }

    /**
     * PUBLIC – Xem chi tiết sản phẩm
     */
    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDto> getById(
            @PathVariable Long id
    ) {
        ProductResponseDto result = productService.getById(id);
        return ResponseEntity.ok(
                BaseResponseDto.success(result, "Lấy thông tin sản phẩm thành công")
        );
    }

    /**
     * PUBLIC – Danh sách sản phẩm
     */
    @GetMapping
    public ResponseEntity<BaseResponseDto> getAll() {
        List<ProductResponseDto> result = productService.getAll();
        return ResponseEntity.ok(
                BaseResponseDto.success(result, "Lấy danh sách sản phẩm thành công")
        );
    }

    /**
     * ADMIN – Xóa sản phẩm
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponseDto> delete(
            @PathVariable Long id
    ) {
        productService.delete(id);
        return ResponseEntity.ok(
                BaseResponseDto.success(null, "Xóa sản phẩm thành công")
        );
    }

    @GetMapping("/page")
    public ResponseEntity<BaseResponseDto> getProductsPage(
            @Valid @ModelAttribute ProductRequest request) {
        return ResponseEntity.ok(
                BaseResponseDto.success(productService.getProducts(request), "Lấy sản phẩm thành công")
        );
    }
}