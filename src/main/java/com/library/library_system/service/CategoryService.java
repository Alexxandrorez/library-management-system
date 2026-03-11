package com.library.library_system.service;

import com.library.library_system.dto.CategoryResponseDTO;
import com.library.library_system.entity.Category;
import com.library.library_system.repository.CategoryRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public CategoryResponseDTO createCategory(String name) {
        log.info("Create category: '{}'", name);

        Category category = new Category();
        category.setName(name);
        Category saved = categoryRepository.save(category);

        log.info("Category saved: ID={}", saved.getId());

        return new CategoryResponseDTO(saved.getId(), saved.getName());
    }

    public Page<CategoryResponseDTO> getAllCategories(Pageable pageable) {
        log.info("Get categories: page={}, size={}", pageable.getPageNumber(), pageable.getPageSize());
        return categoryRepository.findAll(pageable)
                .map(c -> new CategoryResponseDTO(c.getId(), c.getName()));
    }
}