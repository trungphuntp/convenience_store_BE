package com.store.convenience.service;

import com.store.convenience.dto.CategoryDto;
import com.store.convenience.request.CategoryRequest;

import java.util.List;

public interface CategoryService {
    List<CategoryDto> getAll();
    CategoryDto getById(Long id);
    CategoryDto create(CategoryRequest request);
    CategoryDto update(Long id, CategoryRequest request);
    void delete(Long id);
}
