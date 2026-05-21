package com.store.convenience.service.imp;

import com.store.convenience.dto.JwtUserDTO;
import com.store.convenience.dto.TokenDTO;
import com.store.convenience.dto.UserDto;
import com.store.convenience.entity.Role;
import com.store.convenience.entity.User;
import com.store.convenience.mapper.AuthenticationMapper;
import com.store.convenience.mapper.UserMapper;
import com.store.convenience.repository.RoleRepository;
import com.store.convenience.repository.UserRepository;
import com.store.convenience.request.LoginRequest;
import com.store.convenience.request.RegisterRequest;
import com.store.convenience.service.AuthenticationService;
import com.store.convenience.service.DeviceSessionService;
import com.store.convenience.service.NotificationProducer;
import com.store.convenience.utils.JWTHelper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JWTHelper  jwtHelper;
    private final RedisTemplate<String, String> redisTemplateDb;
    private final DeviceSessionService deviceSessionService;
    private final RoleRepository roleRepository;
    private final AuthenticationMapper authenticationMapper;
    private final UserMapper userMapper;
    private final NotificationProducer notificationProducer;

    /***
     * Key redis note
     */
//    token:refresh:{userId}:{user_devices} = refreshToken
    private final String keyRefreshTokenRedis = "token:refresh:";
    //    token:version:{userId} = giá trị version token
    private final String keyVersionRedis = "token:version:";




    @Override
    public TokenDTO login(LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> {
                    // điếm số lần nhập sai
                    return new RuntimeException("Tài khoản hoặc mật khẩu không hợp lệ!");
                });
//        check pass
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new RuntimeException("Tài khoản hoặc mật khẩu không hợp lệ!");
        }
        //        xử lí tokenVersion
        int tokenVersion = 1;
        if (redisTemplateDb.hasKey(keyVersionRedis + user.getId())) {
            tokenVersion = Integer.parseInt(Objects.requireNonNull(redisTemplateDb.opsForValue().get(keyVersionRedis + user.getId())));
        } else {
            redisTemplateDb.opsForValue().set(keyVersionRedis + user.getId(), String.valueOf(tokenVersion));
        }
        String userDevices = UUID.randomUUID().toString();
        String accessToken = jwtHelper.createAccessToken(user.getRole().getName(), tokenVersion, user.getId(), userDevices);
        String refershToken = jwtHelper.createRefreshToken(user.getRole().getName(), user.getId(), keyRefreshTokenRedis, tokenVersion, userDevices);
        deviceSessionService.registerDevice(user.getId(), userDevices, keyRefreshTokenRedis);

        return TokenDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refershToken)
                .devicesId(userDevices)
                .build();
    }

    @Override
    @Transactional
    public UserDto register(RegisterRequest registerRequest) {
        userRepository.findByEmail(registerRequest.getEmail())
                .ifPresent(user -> {
                    throw new RuntimeException("Email đã tồn tại!");
                });

        Role defaultRole = roleRepository.findByNameIgnoreCase("USER")
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .name("USER")
                        .build()));

        User user = authenticationMapper.saveRegister(registerRequest, defaultRole);
        User savedUser = userRepository.save(user);
        notificationProducer.sendRegisterNotification(savedUser.getEmail(), savedUser.getFullName(), savedUser.getId());

        return userMapper.toDto(savedUser);
    }

    @Override
    public TokenDTO refreshToken(String refreshtoken, HttpServletResponse response) {
        JwtUserDTO userJwt = jwtHelper.verifyRefreshToken(refreshtoken, keyRefreshTokenRedis, keyVersionRedis, response);
        String accessToken = jwtHelper.createAccessToken(userJwt.getRole(), userJwt.getTokenVersion(), userJwt.getUserId(), userJwt.getDeviceId());
        String refershToken = jwtHelper.createRefreshToken(userJwt.getRole(), userJwt.getUserId(), keyRefreshTokenRedis, userJwt.getTokenVersion(), userJwt.getDeviceId());
        return TokenDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refershToken)
                .build();
    }

    @Override
    public void logout(String refreshToken, HttpServletResponse response) {
        JwtUserDTO userJwt = jwtHelper.verifyRefreshToken(refreshToken, keyRefreshTokenRedis, keyVersionRedis, response);
        deviceSessionService.logoutDevice(userJwt.getUserId(), userJwt.getDeviceId());
        jwtHelper.revokeAllTokens(userJwt.getUserId(), userJwt.getDeviceId(), keyRefreshTokenRedis, response);
    }
}
