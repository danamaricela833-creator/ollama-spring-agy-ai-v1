package com.codistack.ollama.sb.ollama_web_v2.app.mappers;

import com.codistack.ollama.sb.ollama_web_v2.app.dto.UserDto;
import com.codistack.ollama.sb.ollama_web_v2.app.models.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserDto entityToDto(User entity) {
        if (entity == null) {
            return null;
        }
        return new UserDto(
                entity.getId(),
                entity.getFullName(),
                entity.getEmail(),
                entity.getRole()
        );
    }

    public User dtoToEntity(UserDto dto) {
        if (dto == null) {
            return null;
        }
        User entity = new User(
                dto.fullName(),
                dto.email(),
                dto.role()
        );
        entity.setId(dto.id());
        return entity;
    }

    public void updateEntityFromDto(UserDto dto, User entity) {
        entity.setFullName(dto.fullName());
        entity.setEmail(dto.email());
        entity.setRole(dto.role());
    }
}
