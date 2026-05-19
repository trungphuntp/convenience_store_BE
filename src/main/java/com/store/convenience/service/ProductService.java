package com.store.convenience.service;

import com.store.convenience.dto.ProductResponseDto;
import com.store.convenience.request.ProductRequestDto;

import java.util.List;

public interface ProductService {

    ProductResponseDto create(ProductRequestDto dto);

    ProductResponseDto update(Long id, ProductRequestDto dto);

    ProductResponseDto getById(Long id);

    List<ProductResponseDto> getAll();

    void delete(Long id);
}
