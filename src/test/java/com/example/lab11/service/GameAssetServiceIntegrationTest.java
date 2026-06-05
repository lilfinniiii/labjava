package com.example.lab11.service;

import com.example.lab11.dto.AssetDto;
import com.example.lab11.dto.CreateAssetRequestDto;
import com.example.lab11.entity.Category;
import com.example.lab11.repository.CategoryRepository;
import com.example.lab11.repository.GameAssetRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Testcontainers
class GameAssetServiceIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private GameAssetService gameAssetService;

    @Autowired
    private GameAssetRepository gameAssetRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @BeforeEach
    void setUp() {
        gameAssetRepository.deleteAll();
        categoryRepository.deleteAll();

        Category category = new Category();
        category.setName("3D Model");
        categoryRepository.save(category);
    }

    @Test
    void createAsset_shouldPersistNewAsset() {
        CreateAssetRequestDto dto = new CreateAssetRequestDto();
        dto.setName("Plasma_Rifle");
        dto.setType("3D Model");
        dto.setFileSizeBytes(4_500_000L);

        AssetDto created = gameAssetService.createAsset(dto);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getName()).isEqualTo("Plasma_Rifle");
        assertThat(created.getType()).isEqualTo("3D Model");
        assertThat(gameAssetRepository.existsByName("Plasma_Rifle")).isTrue();
    }

    @Test
    void getAssetById_shouldReturnExistingAsset() {
        CreateAssetRequestDto dto = new CreateAssetRequestDto();
        dto.setName("Cyber_Katana");
        dto.setType("3D Model");
        dto.setFileSizeBytes(1_200_000L);

        AssetDto created = gameAssetService.createAsset(dto);

        AssetDto found = gameAssetService.getAssetById(created.getId());

        assertThat(found.getName()).isEqualTo("Cyber_Katana");
        assertThat(found.getType()).isEqualTo("3D Model");
        assertThat(found.getFileSizeBytes()).isEqualTo(1_200_000L);
    }

    @Test
    void createAsset_withDuplicateName_shouldRejectSecondCreate() {
        CreateAssetRequestDto first = new CreateAssetRequestDto();
        first.setName("Unique_Asset");
        first.setType("3D Model");
        first.setFileSizeBytes(100L);

        CreateAssetRequestDto duplicate = new CreateAssetRequestDto();
        duplicate.setName("Unique_Asset");
        duplicate.setType("3D Model");
        duplicate.setFileSizeBytes(200L);

        gameAssetService.createAsset(first);

        assertThatThrownBy(() -> gameAssetService.createAsset(duplicate))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("already exists");

        assertThat(gameAssetRepository.count()).isEqualTo(1);
        assertThat(gameAssetRepository.findAll().getFirst().getFileSizeBytes()).isEqualTo(100L);
    }

    @Test
    void createAsset_whenCategoryMissing_shouldNotPersistData() {
        CreateAssetRequestDto dto = new CreateAssetRequestDto();
        dto.setName("Ghost_Asset");
        dto.setType("Unknown Category");
        dto.setFileSizeBytes(500L);

        assertThatThrownBy(() -> gameAssetService.createAsset(dto))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("does not exist");

        assertThat(gameAssetRepository.count()).isZero();
        assertThat(gameAssetRepository.existsByName("Ghost_Asset")).isFalse();
    }
}
