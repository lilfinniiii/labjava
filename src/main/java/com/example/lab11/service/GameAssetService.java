package com.example.lab11.service;

import com.example.lab11.dto.AssetDto;
import com.example.lab11.dto.CreateAssetRequestDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface GameAssetService {
    // Модифікований метод для отримання списку з фільтрацією та пагінацією
    Page<AssetDto> getAllAssets(String name, String categoryName, Pageable pageable);

    AssetDto getAssetById(Long id);
    AssetDto createAsset(CreateAssetRequestDto dto);
    AssetDto updateAsset(Long id, CreateAssetRequestDto dto);
    void deleteAsset(Long id);
}