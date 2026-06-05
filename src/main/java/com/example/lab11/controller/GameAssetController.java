package com.example.lab11.controller;

import com.example.lab11.dto.AssetDto;
import com.example.lab11.dto.CreateAssetRequestDto;
import com.example.lab11.service.GameAssetService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assets")
public class GameAssetController {

    private final GameAssetService gameAssetService;

    public GameAssetController(GameAssetService gameAssetService) {
        this.gameAssetService = gameAssetService;
    }

    // ПУНКТ 1 & 2: Модифікований метод з параметром Pageable та фільтрами
    @GetMapping
    public ResponseEntity<Page<AssetDto>> getAllAssets(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String categoryName,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) { // Дефолтні налаштування

        return ResponseEntity.ok(gameAssetService.getAllAssets(name, categoryName, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AssetDto> getAssetById(@PathVariable Long id) {
        return ResponseEntity.ok(gameAssetService.getAssetById(id));
    }

    @PostMapping
    public ResponseEntity<AssetDto> createAsset(@Valid @RequestBody CreateAssetRequestDto dto) {
        return new ResponseEntity<>(gameAssetService.createAsset(dto), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AssetDto> updateAsset(@PathVariable Long id, @Valid @RequestBody CreateAssetRequestDto dto) {
        return ResponseEntity.ok(gameAssetService.updateAsset(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAsset(@PathVariable Long id) {
        gameAssetService.deleteAsset(id);
        return ResponseEntity.noContent().build();
    }
}