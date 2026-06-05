package com.example.lab11.service;

import com.example.lab11.dto.AssetDto;
import com.example.lab11.entity.Category;
import java.util.List;

public interface CategoryService {
    Category createCategory(String name);
    List<Category> getAllCategories();
    List<AssetDto> getAssetsByCategoryId(Long categoryId);
}