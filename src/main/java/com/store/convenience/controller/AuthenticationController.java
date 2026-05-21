package com.store.convenience.controller;

import com.store.convenience.dto.BaseResponseDto;
import com.store.convenience.dto.TokenDTO;
import com.store.convenience.request.LoginRequest;
import com.store.convenience.request.RegisterRequest;
import com.store.convenience.service.AuthenticationService;
import com.store.convenience.utils.CookieHelper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthenticationController {
    @Value("${client.url}")
    private String clientUrl;

    private final AuthenticationService authService;
    private final CookieHelper cookieHelper;


    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        TokenDTO tokenDTO = authService.login(request);
        cookieHelper.addRefreshTokenCookie(response, tokenDTO.getRefreshToken());
        cookieHelper.addAccessTokenCookie(response, tokenDTO.getAccessToken());
        return ResponseEntity.ok(BaseResponseDto.success(tokenDTO, "OK"));

    }

    @PostMapping("/register")
    public ResponseEntity<?> regsiter(@Valid @RequestBody RegisterRequest registerRequest) {
        return ResponseEntity.ok(BaseResponseDto.success(authService.register(registerRequest), "OK"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(HttpServletRequest request,
                                          HttpServletResponse response) {
        String refreshTokenRequest = cookieHelper.getRefreshToken(request).orElse(null);
        if (refreshTokenRequest == null || refreshTokenRequest.isEmpty()) {
            throw new RuntimeException("Không tìm thấy Refresh Token!");
        }
        try {
            TokenDTO tokenDTO = authService.refreshToken(refreshTokenRequest, response);
            cookieHelper.addRefreshTokenCookie(response, tokenDTO.getRefreshToken());
            cookieHelper.addAccessTokenCookie(response, tokenDTO.getAccessToken());
            return ResponseEntity.ok(BaseResponseDto.success(tokenDTO, "OK"));
        } catch (RuntimeException e) {
            cookieHelper.clearRefreshTokenCookie(response);
            cookieHelper.clearAccessTokenCookie(response);
            throw e;
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout( HttpServletRequest request,HttpServletResponse response) {
        try {
            String refreshToken = cookieHelper.getRefreshToken(request).orElse(null);
            if (refreshToken == null || refreshToken.isEmpty()) {
                throw new RuntimeException("Token không hợp lệ!");
            }
            authService.logout(refreshToken, response);
            return ResponseEntity.ok(BaseResponseDto.success("Đăng xuất thành công!", "OK"));
        } catch (RuntimeException  e) {
            throw new RuntimeException("Token không hợp lệ!");
        }
    }

//    @GetMapping("/google")
//    public void loginGoogle(HttpServletResponse response) throws IOException {
//        String url = authService.buildUrlLoginGoogle();
//        if (url == null) {
//            throw new RuntimeException("Lỗi đăng nhập google vui lòng thử lại!");
//        }
//        response.sendRedirect(url);
//    }

//
//    @GetMapping("/google/callback")
//    public void googleCallback(
//            @RequestParam("code") String code,
//            HttpServletResponse response, HttpServletRequest request
//    ) throws IOException {
//        TokenDTO tokenDTO = authService.loginGoogleHandler(code);
//        cookieHelper.addRefreshTokenCookie(response, tokenDTO.getRefreshToken());
//        cookieHelper.addAccessTokenCookies(response, tokenDTO.getAccessToken());
//
//        String redirectUrl = UriComponentsBuilder
//                .fromUriString(clientUrl + "/login")
//                .queryParam("token", tokenDTO.getAccessToken())
//                .queryParam("refresh", tokenDTO.getRefreshToken())
//                .queryParam("devicesId", tokenDTO.getDevicesId())
//                .build()
//                .toUriString();
//        response.sendRedirect(redirectUrl);
//    }


}
