package com.example.lab11.service.impl;

import com.example.lab11.dto.AssetDto;
import com.example.lab11.entity.Category;
import com.example.lab11.entity.GameAsset;
import com.example.lab11.repository.CategoryRepository;
import com.example.lab11.repository.GameAssetRepository;
import com.example.lab11.service.CategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final GameAssetRepository gameAssetRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository, GameAssetRepository gameAssetRepository) {
        this.categoryRepository = categoryRepository;
        this.gameAssetRepository = gameAssetRepository;
    }

    @Override
    @Transactional
    public Category createCategory(String name) {
        if (categoryRepository.existsByName(name)) {
            throw new RuntimeException("Category '" + name + "' already exists!");
        }
        Category category = new Category();
        category.setName(name);
        return categoryRepository.save(category);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssetDto> getAssetsByCategoryId(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new RuntimeException("Category not found with id: " + categoryId);
        }
        return gameAssetRepository.findByCategoryId(categoryId).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    private AssetDto convertToDto(GameAsset asset) {
        AssetDto dto = new AssetDto();
        dto.setId(asset.getId());
        dto.setName(asset.getName());
        // Мапимо назву категорії назад у поле type нашого DTO, щоб не ламати старі контракти
        dto.setType(asset.getCategory().getName());
        dto.setFileSizeBytes(asset.getFileSizeBytes());
        return dto;
    }
}