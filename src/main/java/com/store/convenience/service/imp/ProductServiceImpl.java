package com.store.convenience.service.imp;

import com.store.convenience.dto.ProductResponseDto;
import com.store.convenience.entity.Category;
import com.store.convenience.entity.Product;
import com.store.convenience.mapper.ProductMapper;
import com.store.convenience.repository.CategoryRepository;
import com.store.convenience.repository.ProductRepository;
import com.store.convenience.request.ProductRequest;
import com.store.convenience.request.ProductRequestDto;
import com.store.convenience.service.ProductService;
import com.store.convenience.specification.ProductSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Override
    public ProductResponseDto create(ProductRequestDto dto) {
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        return productMapper.toDto(productRepository.save(productMapper.toEntity(dto, category)));
    }

    @Override
    public ProductResponseDto update(Long id, ProductRequestDto dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        productMapper.updateEntity(product, dto, category);

        return productMapper.toDto(product);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponseDto getById(Long id) {
        return productRepository.findById(id)
                .map(productMapper::toDto)
                .orElseThrow(() -> new RuntimeException("Product not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponseDto> getAll() {
        List<Product> products = productRepository.findAllByActiveTrue();
        return products.stream()
                .map(productMapper::toDto)
                .toList();
    }

    @Override
    public void delete(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setActive(false);
        productRepository.save(product);
    }

    public Page<ProductResponseDto> getProducts(ProductRequest request) {
        Pageable pageable = PageRequest.of(request.getPageNumber(), request.getPageSize());

        Specification<Product> spec = ProductSpecification.buildFilter(
                request.getKeyword(),
                request.getMinPrice(),
                request.getMaxPrice(),
                request.getCategoryId()
        );

        return productRepository.findAll(spec, pageable).map(productMapper::toDto);
    }
}
