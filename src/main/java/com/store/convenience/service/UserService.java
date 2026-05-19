package com.store.convenience.service;

import com.store.convenience.dto.UserDto;
import com.store.convenience.request.UserRequest;

import java.util.List;

public interface UserService {

    List<UserDto> getAll();

    UserDto getById(String id);

    UserDto create(UserRequest request);

    UserDto update(String id, UserRequest request);

    void delete(String id);
}
