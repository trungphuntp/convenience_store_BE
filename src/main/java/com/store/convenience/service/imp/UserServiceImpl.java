package com.store.convenience.service.imp;

import com.store.convenience.dto.UserDto;
import com.store.convenience.entity.Role;
import com.store.convenience.entity.User;
import com.store.convenience.mapper.UserMapper;
import com.store.convenience.repository.RoleRepository;
import com.store.convenience.repository.UserRepository;
import com.store.convenience.request.UserRequest;
import com.store.convenience.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public List<UserDto> getAll() {
        return userRepository.findAllByActiveTrue()
                .stream()
                .map(userMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getById(String id) {
        User user = userRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return userMapper.toDto(user);
    }

    @Override
    public UserDto create(UserRequest request) {
        Role role = roleRepository.findByName(request.getRole())
                .orElseThrow(() -> new RuntimeException("Role not found"));

        User user = userMapper.toEntity(request);
        user.setRole(role);

        return userMapper.toDto(userRepository.save(user));
    }

    @Override
    public UserDto update(String id, UserRequest request) {
        User user = userRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Role role = roleRepository.findByName(request.getRole())
                .orElseThrow(() -> new RuntimeException("Role not found"));

        userMapper.update(user, request, role);
        return userMapper.toDto(user);
    }

    @Override
    public void delete(String id) {
        User user = userRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(false);
    }
}
