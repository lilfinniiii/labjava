package com.example.lab11.service.impl;

import com.example.lab11.dto.AssetDto;
import com.example.lab11.dto.CreateAssetRequestDto;
import com.example.lab11.entity.Category;
import com.example.lab11.entity.GameAsset;
import com.example.lab11.repository.CategoryRepository;
import com.example.lab11.repository.GameAssetRepository;
import com.example.lab11.service.GameAssetService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
@Service
public class GameAssetServiceImpl implements GameAssetService {

    private final GameAssetRepository gameAssetRepository;
    private final CategoryRepository categoryRepository; // Додали репозиторій категорій для зв'язку

    // Впровадження обох репозиторіїв через єдиний конструктор
    public GameAssetServiceImpl(GameAssetRepository gameAssetRepository, CategoryRepository categoryRepository) {
        this.gameAssetRepository = gameAssetRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<AssetDto> getAllAssets(String name, String categoryName, Pageable pageable) {
        // Викликаємо JPQL-запит із репозиторію
        Page<GameAsset> assetPage = gameAssetRepository.findAssetsWithFilter(name, categoryName, pageable);

        // Мапимо сторінку сутностей Page<GameAsset> у сторінку DTO Page<AssetDto>
        return assetPage.map(this::convertToDto);
    }

    @Override
    @Transactional(readOnly = true)
    public AssetDto getAssetById(Long id) {
        GameAsset asset = gameAssetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Game asset not found with id: " + id));
        return convertToDto(asset);
    }

    @Override
    @Transactional
    public AssetDto createAsset(CreateAssetRequestDto dto) {
        // Перевірка складної бізнес-логіки: унікальність імені асета
        if (gameAssetRepository.existsByName(dto.getName())) {
            throw new RuntimeException("Asset with name '" + dto.getName() + "' already exists!");
        }

        // Шукаємо категорію (тип) в базі даних за назвою, яку передав клієнт
        Category category = categoryRepository.findByName(dto.getType())
                .orElseThrow(() -> new RuntimeException("Category (Type) '" + dto.getType() + "' does not exist. Create it first!"));

        GameAsset asset = new GameAsset();
        asset.setName(dto.getName());
        asset.setFileSizeBytes(dto.getFileSizeBytes());
        asset.setCategory(category); // Встановлюємо зв'язок @ManyToOne

        GameAsset savedAsset = gameAssetRepository.save(asset);
        return convertToDto(savedAsset);
    }

    @Override
    @Transactional
    public AssetDto updateAsset(Long id, CreateAssetRequestDto dto) {
        GameAsset existingAsset = gameAssetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Game asset not found with id: " + id));

        // Перевірка унікальності при зміні імені
        if (!existingAsset.getName().equals(dto.getName()) && gameAssetRepository.existsByName(dto.getName())) {
            throw new RuntimeException("Asset with name '" + dto.getName() + "' already exists!");
        }

        // Перевіряємо чи існує новий тип (категорія) в БД
        Category category = categoryRepository.findByName(dto.getType())
                .orElseThrow(() -> new RuntimeException("Category (Type) '" + dto.getType() + "' does not exist. Create it first!"));

        existingAsset.setName(dto.getName());
        existingAsset.setFileSizeBytes(dto.getFileSizeBytes());
        existingAsset.setCategory(category); // Оновлюємо зв'язок

        GameAsset updatedAsset = gameAssetRepository.save(existingAsset);
        return convertToDto(updatedAsset);
    }

    @Override
    @Transactional
    public void deleteAsset(Long id) {
        if (!gameAssetRepository.existsById(id)) {
            throw new RuntimeException("Game asset not found with id: " + id);
        }
        gameAssetRepository.deleteById(id);
    }

    // Оновлений мапінг: дістаємо текстову назву типу зі зв'язаної сутності Category
    private AssetDto convertToDto(GameAsset asset) {
        AssetDto dto = new AssetDto();
        dto.setId(asset.getId());
        dto.setName(asset.getName());
        dto.setFileSizeBytes(asset.getFileSizeBytes());

        // Мапимо назву категорії в поле type нашого AssetDto
        if (asset.getCategory() != null) {
            dto.setType(asset.getCategory().getName());
        }

        return dto;
    }
}