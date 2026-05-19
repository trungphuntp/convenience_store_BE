package com.store.convenience.controller;

import com.store.convenience.dto.BaseResponseDto;
import com.store.convenience.request.CategoryRequest;
import com.store.convenience.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<BaseResponseDto> getAll() {
        return ResponseEntity.ok(
                BaseResponseDto.success(categoryService.getAll(), "Lấy danh sách danh mục thành công")
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(
                BaseResponseDto.success(categoryService.getById(id), "Lấy thông tin danh mục thành công")
        );
    }

    @PostMapping
    public ResponseEntity<BaseResponseDto> create(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(
                BaseResponseDto.success(categoryService.create(request), "Tạo danh mục thành công")
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<BaseResponseDto> update(@PathVariable Long id,
                                                   @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(
                BaseResponseDto.success(categoryService.update(id, request), "Cập nhật danh mục thành công")
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponseDto> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return ResponseEntity.ok(
                BaseResponseDto.success(null, "Xóa danh mục thành công")
        );
    }
}
