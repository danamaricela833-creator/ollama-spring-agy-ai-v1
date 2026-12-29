package com.ollamaweb.catalog.mapper;

import com.ollamaweb.catalog.dto.ProductRequestDto;
import com.ollamaweb.catalog.dto.ProductResponseDto;
import com.ollamaweb.catalog.model.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {

    public Product toEntity(ProductRequestDto dto) {
        Product product = new Product();
        product.setName(dto.getName().trim());
        product.setDescription(dto.getDescription().trim());
        product.setPrice(dto.getPrice());
        product.setStock(dto.getStock());
        return product;
    }

    public void updateEntity(Product entity, ProductRequestDto dto) {
        entity.setName(dto.getName().trim());
        entity.setDescription(dto.getDescription().trim());
        entity.setPrice(dto.getPrice());
        entity.setStock(dto.getStock());
    }

    public ProductResponseDto toResponseDto(Product entity) {
        return new ProductResponseDto(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getPrice(),
                entity.getStock(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public ProductRequestDto toRequestDto(ProductResponseDto responseDto) {
        return new ProductRequestDto(
                responseDto.name(),
                responseDto.description(),
                responseDto.price(),
                responseDto.stock()
        );
    }
}
