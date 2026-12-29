package com.ollamaweb.api.service;

import com.ollamaweb.api.dto.UserCreateRequest;
import com.ollamaweb.api.dto.UserResponse;
import com.ollamaweb.api.dto.UserUpdateRequest;

import java.util.List;

public interface UserService {

    UserResponse create(UserCreateRequest request);

    List<UserResponse> findAll();

    UserResponse findById(Long id);

    UserResponse update(Long id, UserUpdateRequest request);

    void delete(Long id);
}
