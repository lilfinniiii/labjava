package com.example.lab11.controller;

import com.example.lab11.dto.AssetDto;
import com.example.lab11.entity.Category;
import com.example.lab11.service.CategoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<Category> createCategory(@RequestParam String name) {
        return ResponseEntity.ok(categoryService.createCategory(name));
    }

    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    // Ендпоінт для Пункту 4 задания
    @GetMapping("/{id}/assets")
    public ResponseEntity<List<AssetDto>> getAssetsByCategory(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getAssetsByCategoryId(id));
    }
}