package com.codistack.ollama.sb.ollama_web_v2.app.services;

import com.codistack.ollama.sb.ollama_web_v2.app.dto.UserDto;
import com.codistack.ollama.sb.ollama_web_v2.app.mappers.UserMapper;
import com.codistack.ollama.sb.ollama_web_v2.app.models.User;
import com.codistack.ollama.sb.ollama_web_v2.app.repositories.UserRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository repository;
    private final UserMapper mapper;

    public UserService(UserRepository repository, UserMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<UserDto> findAll() {
        return repository.findAll().stream()
                .map(mapper::entityToDto)
                .toList();
    }

    public UserDto findById(Long id) {
        User entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado con id: " + id));
        return mapper.entityToDto(entity);
    }

    @Transactional
    public UserDto create(UserDto dto) {
        if (repository.existsByEmail(dto.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ya existe un usuario registrado con el correo: " + dto.email());
        }
        User entity = mapper.dtoToEntity(dto);
        entity.setId(null);
        User saved = repository.save(entity);
        return mapper.entityToDto(saved);
    }

    @Transactional
    public UserDto update(Long id, UserDto dto) {
        User existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado con id: " + id));

        if (!existing.getEmail().equalsIgnoreCase(dto.email()) && repository.existsByEmail(dto.email())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Ya existe un usuario registrado con el correo: " + dto.email());
        }

        mapper.updateEntityFromDto(dto, existing);
        User saved = repository.save(existing);
        return mapper.entityToDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Usuario no encontrado con id: " + id);
        }
        repository.deleteById(id);
    }
}
