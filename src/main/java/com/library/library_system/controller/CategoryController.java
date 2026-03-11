package com.library.library_system.controller;

import com.library.library_system.dto.CategoryRequestDTO;
import com.library.library_system.dto.CategoryResponseDTO;
import com.library.library_system.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }


    @PostMapping
    @Operation(summary = "Create category")
    public ResponseEntity<CategoryResponseDTO> create(
            @Valid @RequestBody CategoryRequestDTO categoryRequest) {
        CategoryResponseDTO response = categoryService.createCategory(categoryRequest.getName());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }



    @GetMapping
    @Operation(summary = "Get all categories")
    public ResponseEntity<Page<CategoryResponseDTO>> getAll(
            @ParameterObject @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(categoryService.getAllCategories(pageable));
    }
}