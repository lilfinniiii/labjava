package com.example.lab11.controller;

import com.example.lab11.dto.CreateAssetRequestDto;
import com.example.lab11.entity.Category;
import com.example.lab11.entity.GameAsset;
import com.example.lab11.repository.CategoryRepository;
import com.example.lab11.repository.GameAssetRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@ActiveProfiles("test")
@AutoConfigureMockMvc(addFilters = false)
@Testcontainers
public class GameAssetControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private GameAssetRepository gameAssetRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Category testCategory;

    @BeforeEach
    void setUp() {
        gameAssetRepository.deleteAll();
        categoryRepository.deleteAll();

        testCategory = new Category();
        testCategory.setName("3D Model");
        testCategory = categoryRepository.save(testCategory);
    }

    @Test
    void createAsset_ShouldReturnCreated_AndSaveToDatabase() throws Exception {
        CreateAssetRequestDto requestDto = new CreateAssetRequestDto();
        requestDto.setName("Plasma_Rifle");
        requestDto.setType("3D Model");
        requestDto.setFileSizeBytes(4500000L);

        mockMvc.perform(post("/api/assets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Plasma_Rifle"))
                .andExpect(jsonPath("$.type").value("3D Model"));

        assertThat(gameAssetRepository.existsByName("Plasma_Rifle")).isTrue();
    }

    @Test
    void getAssetById_ShouldReturnOk_AndReturnCorrectJson() throws Exception {
        GameAsset asset = new GameAsset();
        asset.setName("Cyber_Katana");
        asset.setCategory(testCategory);
        asset.setFileSizeBytes(1200000L);
        GameAsset savedAsset = gameAssetRepository.save(asset);

        mockMvc.perform(get("/api/assets/" + savedAsset.getId()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Cyber_Katana"))
                .andExpect(jsonPath("$.type").value("3D Model"))
                .andExpect(jsonPath("$.fileSizeBytes").value(1200000L));
    }
}