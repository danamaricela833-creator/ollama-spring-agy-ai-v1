package com.ollamaweb.catalog.service;

import com.ollamaweb.catalog.dto.ProductRequestDto;
import com.ollamaweb.catalog.dto.ProductResponseDto;

import java.util.List;

public interface ProductService {

    List<ProductResponseDto> findAll(String query);

    ProductResponseDto findById(Long id);

    ProductResponseDto create(ProductRequestDto requestDto);

    ProductResponseDto update(Long id, ProductRequestDto requestDto);

    void delete(Long id);
}
