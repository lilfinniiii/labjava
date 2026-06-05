package com.example.lab11.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateAssetRequestDto {

    @NotBlank(message = "Назва активу не може бути порожньою")
    @Size(min = 2, max = 100, message = "Назва має бути від 2 до 100 символів")
    private String name;

    @NotBlank(message = "Тип активу (напр., 3D, Audio, Texture) є обов'язковим")
    private String type;

    @NotNull(message = "Розмір файлу має бути вказаний")
    @Positive(message = "Розмір файлу повинен бути більшим за 0")
    private Long fileSizeBytes;
}