package com.store.convenience.service;

import com.store.convenience.dto.TokenDTO;
import com.store.convenience.dto.UserDto;
import com.store.convenience.request.LoginRequest;
import com.store.convenience.request.RegisterRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthenticationService {
    TokenDTO login(LoginRequest loginRequest);
    UserDto register(RegisterRequest registerRequest);
    TokenDTO refreshToken(String refreshtoken, HttpServletResponse response);
    void logout(String refreshToken, HttpServletResponse response);
}
