package com.ollamaweb.catalog.service;

import com.ollamaweb.catalog.dto.ProductRequestDto;
import com.ollamaweb.catalog.dto.ProductResponseDto;
import com.ollamaweb.catalog.exception.ProductNotFoundException;
import com.ollamaweb.catalog.mapper.ProductMapper;
import com.ollamaweb.catalog.model.Product;
import com.ollamaweb.catalog.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    public ProductServiceImpl(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    @Override
    public List<ProductResponseDto> findAll(String query) {
        List<Product> products;
        if (query != null && !query.isBlank()) {
            String trimmed = query.trim();
            products = productRepository
                    .findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderByCreatedAtDesc(
                            trimmed,
                            trimmed
                    );
        } else {
            products = productRepository.findAllByOrderByCreatedAtDesc();
        }
        return products.stream()
                .map(productMapper::toResponseDto)
                .toList();
    }

    @Override
    public ProductResponseDto findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return productMapper.toResponseDto(product);
    }

    @Override
    @Transactional
    public ProductResponseDto create(ProductRequestDto requestDto) {
        Product product = productMapper.toEntity(requestDto);
        Product saved = productRepository.save(product);
        return productMapper.toResponseDto(saved);
    }

    @Override
    @Transactional
    public ProductResponseDto update(Long id, ProductRequestDto requestDto) {
        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        productMapper.updateEntity(existing, requestDto);
        Product updated = productRepository.save(existing);
        return productMapper.toResponseDto(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
    }
}
