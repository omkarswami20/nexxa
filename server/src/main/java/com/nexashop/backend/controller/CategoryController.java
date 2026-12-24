package com.nexashop.backend.controller;

import com.nexashop.backend.dto.CategoryRequest;
import com.nexashop.backend.dto.CategoryResponse;
import com.nexashop.backend.entity.Category;
import com.nexashop.backend.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@io.swagger.v3.oas.annotations.tags.Tag(name = "Category")
@RestController
@RequestMapping({"/api/v1/categories", "/api/categories"})
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @io.swagger.v3.oas.annotations.Operation(summary = "List categories")
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        List<CategoryResponse> categoryResponses = categories.stream()
                .map(CategoryResponse::new)
                .collect(Collectors.toList());
        return ResponseEntity.ok(categoryResponses);
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @io.swagger.v3.oas.annotations.Operation(summary = "Create a category (admin)", security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth"))
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        Category category = categoryService.createCategory(request);
        return ResponseEntity.ok(new CategoryResponse(category));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @io.swagger.v3.oas.annotations.Operation(summary = "Update a category (admin)", security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth"))
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        Category category = categoryService.updateCategory(id, request);
        return ResponseEntity.ok(new CategoryResponse(category));
    }

    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @io.swagger.v3.oas.annotations.Operation(summary = "Delete a category (admin)", security = @io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth"))
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok().build();
    }
}
