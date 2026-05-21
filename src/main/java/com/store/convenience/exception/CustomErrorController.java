package com.store.convenience.exception;

import com.store.convenience.dto.BaseResponseDto;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public ResponseEntity<BaseResponseDto> handleError(HttpServletRequest request) {

        // ✅ Dùng đúng attribute của Jakarta EE (Spring Boot 3+)
        Integer statusCode = (Integer) request.getAttribute("jakarta.servlet.error.status_code");
        String message = (String) request.getAttribute("jakarta.servlet.error.message");

        // ✅ Nếu không có status code thật sự → không phải lỗi, bỏ qua
        if (statusCode == null) {
            return null; // hoặc trả 404 tùy ý
        }

        HttpStatus httpStatus = HttpStatus.resolve(statusCode);
        if (httpStatus == null) {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
        }

        String responseMessage = (message != null && !message.isBlank())
                ? message
                : httpStatus.getReasonPhrase();

        return ResponseEntity.status(httpStatus)
                .body(BaseResponseDto.error(responseMessage, httpStatus));
    }
}