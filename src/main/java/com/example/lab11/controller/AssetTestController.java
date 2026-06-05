package com.example.lab11.controller;

import com.example.lab11.dto.AssetDto;
import com.example.lab11.dto.CreateAssetRequestDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test-assets")
public class AssetTestController {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssetDto testCreate(@Valid @RequestBody CreateAssetRequestDto requestDto) {
        // Якщо валідація пройшла успішно, просто мапуємо у вихідний DTO для тесту
        AssetDto response = new AssetDto();
        response.setId(1L);
        response.setName(requestDto.getName());
        response.setType(requestDto.getType());
        response.setFileSizeBytes(requestDto.getFileSizeBytes());
        return response;
    }
}