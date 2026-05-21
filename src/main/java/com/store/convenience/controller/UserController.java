package com.store.convenience.controller;

import com.store.convenience.config.CustomUserDetails;
import com.store.convenience.dto.BaseResponseDto;
import com.store.convenience.request.UserRequest;
import com.store.convenience.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<BaseResponseDto> getProfile(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        return ResponseEntity.ok(
                BaseResponseDto.success(userService.getById(userDetails.getUserId()), "Lấy thông tin cá nhân thành công")
        );
    }

    @GetMapping
    public ResponseEntity<BaseResponseDto> getAll() {
        return ResponseEntity.ok(
                BaseResponseDto.success(userService.getAll(), "Lấy danh sách người dùng thành công")
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaseResponseDto> getById(@PathVariable String id) {
        return ResponseEntity.ok(
                BaseResponseDto.success(userService.getById(id), "Lấy thông tin người dùng thành công")
        );
    }

    @PostMapping
    public ResponseEntity<BaseResponseDto> create(@Valid @RequestBody UserRequest request) {
        return ResponseEntity.ok(
                BaseResponseDto.success(userService.create(request), "Tạo người dùng thành công")
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<BaseResponseDto> update(@PathVariable String id,
                                                   @Valid @RequestBody UserRequest request) {
        return ResponseEntity.ok(
                BaseResponseDto.success(userService.update(id, request), "Cập nhật người dùng thành công")
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<BaseResponseDto> delete(@PathVariable String id) {
        userService.delete(id);
        return ResponseEntity.ok(
                BaseResponseDto.success(null, "Xóa người dùng thành công")
        );
    }
}
