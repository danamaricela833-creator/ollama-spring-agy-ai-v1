package com.codistack.ollama.sb.ollama_web_v2.app.mappers;

import com.codistack.ollama.sb.ollama_web_v2.app.dto.ProductDto;
import com.codistack.ollama.sb.ollama_web_v2.app.models.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public ProductDto entityToDto(Product entity) {
        if (entity == null) {
            return null;
        }
        return new ProductDto(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getPrice(),
                entity.getStock()
        );
    }

    public Product dtoToEntity(ProductDto dto) {
        if (dto == null) {
            return null;
        }
        Product entity = new Product(
                dto.name(),
                dto.description(),
                dto.price(),
                dto.stock()
        );
        entity.setId(dto.id());
        return entity;
    }

    public void updateEntityFromDto(ProductDto dto, Product entity) {
        entity.setName(dto.name());
        entity.setDescription(dto.description());
        entity.setPrice(dto.price());
        entity.setStock(dto.stock());
    }
}
