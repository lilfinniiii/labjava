package com.example.lab11.dto;
import lombok.Data;

@Data
public class AuthRequestDto {
    private String email;
    private String password;
}