package com.example.lab11.dto;

import lombok.Data;

@Data
public class AssetDto {
    private Long id;
    private String name;
    private String type;
    private Long fileSizeBytes;
}