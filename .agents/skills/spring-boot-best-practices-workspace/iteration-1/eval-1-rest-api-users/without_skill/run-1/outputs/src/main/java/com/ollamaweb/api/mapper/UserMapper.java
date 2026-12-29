package com.ollamaweb.api.mapper;

import com.ollamaweb.api.dto.UserCreateRequest;
import com.ollamaweb.api.dto.UserResponse;
import com.ollamaweb.api.dto.UserUpdateRequest;
import com.ollamaweb.api.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserCreateRequest request, String encodedPassword) {
        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setRole(request.getRole());
        user.setPassword(encodedPassword);
        return user;
    }

    public void updateEntity(User user, UserUpdateRequest request, String encodedPassword) {
        user.setFullName(request.getFullName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setRole(request.getRole());
        if (encodedPassword != null) {
            user.setPassword(encodedPassword);
        }
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
