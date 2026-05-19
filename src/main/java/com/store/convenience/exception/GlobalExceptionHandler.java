package com.store.convenience.exception;

import com.store.convenience.dto.BaseResponseDto;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * =========================
     * 1. LỖI VALIDATION (@Valid)
     * =========================
     * Bắt các lỗi @NotNull, @NotBlank, @Min, @Positive, ...
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BaseResponseDto> handleValidationException(
            MethodArgumentNotValidException ex
    ) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(error.getField(), error.getDefaultMessage())
                );

        return ResponseEntity.badRequest()
                .body(BaseResponseDto.validationError(errors));
    }

    /**
     * =========================
     * 2. JSON SAI FORMAT
     * =========================
     * Ví dụ: price = "abc", date sai định dạng
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<BaseResponseDto> handleJsonParseException(
            HttpMessageNotReadableException ex
    ) {
        return ResponseEntity.badRequest()
                .body(BaseResponseDto.error(
                        "Dữ liệu gửi lên không đúng định dạng",
                        HttpStatus.BAD_REQUEST
                ));
    }

    /**
     * =========================
     * 3. LỖI NGHIỆP VỤ
     * =========================
     * Ví dụ: Product not found, Category not found
     */
    @ExceptionHandler({RuntimeException.class, IllegalArgumentException.class})
    public ResponseEntity<BaseResponseDto> handleBusinessException(
            RuntimeException ex
    ) {
        return ResponseEntity.badRequest()
                .body(BaseResponseDto.error(
                        ex.getMessage(),
                        HttpStatus.BAD_REQUEST
                ));
    }

    /**
     * =========================
     * 4. LỖI 500 – CHƯA BIẾT
     * =========================
     * Bắt tất cả lỗi còn lại
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponseDto> handleAllException(
            Exception ex
    ) {
        // Log để debug production
        ex.printStackTrace();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(BaseResponseDto.error(
                        "Hệ thống đang gặp sự cố, vui lòng thử lại sau",
                        HttpStatus.INTERNAL_SERVER_ERROR
                ));
    }


//    📌 409 Conflict = xung đột dữ liệu
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<BaseResponseDto> handleDataIntegrityViolation(
            DataIntegrityViolationException ex
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(BaseResponseDto.error(
                        "Không thể xóa sản phẩm vì sản phẩm đã được sử dụng trong đơn hàng",
                        HttpStatus.CONFLICT
                ));
    }
}
