package com.store.convenience.dto;

import lombok.*;
import org.springframework.http.HttpStatus;

import java.util.Map;

@Builder
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BaseResponseDto {
    private int code;
    private String message;
    private Object data;

    public static BaseResponseDto success(Object data, String message) {
        return new BaseResponseDto(HttpStatus.OK.value(), message, data);
    }

    public static BaseResponseDto error(String message, HttpStatus status) {
        return new BaseResponseDto(status.value(), message, null);
    }

    public static BaseResponseDto validationError(Map<String, String> errors) {
        return new BaseResponseDto(HttpStatus.BAD_REQUEST.value(), "Dữ liệu không hợp lệ!", errors);
    }
}
