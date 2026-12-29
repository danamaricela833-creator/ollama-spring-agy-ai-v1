package com.codistack.ollama.sb.ollama_web_v2.app.services;

import com.codistack.ollama.sb.ollama_web_v2.app.dto.ProductDto;
import com.codistack.ollama.sb.ollama_web_v2.app.mappers.ProductMapper;
import com.codistack.ollama.sb.ollama_web_v2.app.models.Product;
import com.codistack.ollama.sb.ollama_web_v2.app.repositories.ProductRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository repository;
    private final ProductMapper mapper;

    public ProductService(ProductRepository repository, ProductMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    public List<ProductDto> findAll() {
        return repository.findAllByOrderByNameAsc().stream()
                .map(mapper::entityToDto)
                .toList();
    }

    public ProductDto findById(Long id) {
        Product entity = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado con id: " + id));
        return mapper.entityToDto(entity);
    }

    @Transactional
    public ProductDto create(ProductDto dto) {
        Product entity = mapper.dtoToEntity(dto);
        entity.setId(null);
        Product saved = repository.save(entity);
        return mapper.entityToDto(saved);
    }

    @Transactional
    public ProductDto update(Long id, ProductDto dto) {
        Product existing = repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado con id: " + id));
        mapper.updateEntityFromDto(dto, existing);
        Product saved = repository.save(existing);
        return mapper.entityToDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Producto no encontrado con id: " + id);
        }
        repository.deleteById(id);
    }
}
