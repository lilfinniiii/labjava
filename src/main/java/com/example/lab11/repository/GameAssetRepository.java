package com.example.lab11.repository;

import com.example.lab11.entity.GameAsset;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface GameAssetRepository extends JpaRepository<GameAsset, Long> {

    boolean existsByName(String name);
    java.util.List<GameAsset> findByCategoryId(Long categoryId);

    // ПУНКТ 5: JPQL-запит для фільтрації за назвою асета та типом (категорією) з підтримкою пагінації
    @Query("SELECT a FROM GameAsset a JOIN a.category c WHERE " +
            "(CAST(:name AS string) IS NULL OR LOWER(a.name) LIKE LOWER(CONCAT('%', CAST(:name AS string), '%'))) AND " +
            "(CAST(:categoryName AS string) IS NULL OR LOWER(c.name) LIKE LOWER(CONCAT('%', CAST(:categoryName AS string), '%')))")
    Page<GameAsset> findAssetsWithFilter(
            @Param("name") String name,
            @Param("categoryName") String categoryName,
            Pageable pageable
    );
}