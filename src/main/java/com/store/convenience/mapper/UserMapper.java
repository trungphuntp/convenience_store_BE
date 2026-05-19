package com.store.convenience.mapper;

import com.store.convenience.dto.UserDto;
import com.store.convenience.entity.Role;
import com.store.convenience.entity.User;
import com.store.convenience.request.UserRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserMapper {

    private final PasswordEncoder passwordEncoder;

    public UserDto toDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().getName())
                .build();
    }

    public User toEntity(UserRequest request) {
        return User.builder()
                .id(UUID.randomUUID().toString())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .active(true)
                .build();
    }

    public void update(User user, UserRequest request, Role role) {
        user.setFullName(request.getFullName());
        user.setRole(role);
    }
}
