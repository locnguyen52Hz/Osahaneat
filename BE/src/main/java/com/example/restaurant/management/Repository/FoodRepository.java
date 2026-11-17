package com.example.restaurant.management.Repository;

import com.example.restaurant.management.Entity.Food;
import com.example.restaurant.management.dto.FoodDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FoodRepository extends JpaRepository<Food, Integer>, JpaSpecificationExecutor<Food>, FoodRepositoryCustom {

    Food findFoodById(Integer foodId);


    @Query("""
                SELECT f
                FROM Food f
                JOIN FETCH f.currentVersion
                WHERE f.id IN :foodIds
            """)
    List<Food> findAllWithCurrentVersionByIdIn(
            @Param("foodIds") List<Integer> foodIds
    );

    @Query("""
                SELECT f
                FROM Food f
                JOIN FETCH f.currentVersion
                WHERE f.id IN :foodIds
            """)
    List<Food> findAllWithCurrentVersionById(
            @Param("foodIds") List<Integer> foodIds
    );

    @Query("""
                SELECT f
                FROM Food f
                JOIN FETCH f.currentVersion
                WHERE f.category.id = :categoryId
                  AND f.shop.id = :shopId
                  AND f.deleted = false
            """)
    List<Food> findFoodsWithCurrentVersion(
            @Param("categoryId") Integer categoryId,
            @Param("shopId") Integer shopId
    );

    Food findByIdAndShop_IdAndCategory_IdAndDeletedFalse(Integer id, Integer shopId, Integer categoryId);

    Food findByIdAndShop_Id(Integer id, Integer shopsId);

    @Query(value = """
            SELECT new com.example.restaurant.management.dto.FoodDto(
                f.id,
                f.name,
                f.description,
                fv.price,
                f.image,
                s.id,
                s.shopName
            )
            FROM Food f
            JOIN f.shop s
            JOIN f.currentVersion fv
            WHERE f.category.id = :categoryId
              AND f.deleted = false
            """, countQuery = """
            SELECT COUNT(f)
            FROM Food f
            WHERE f.category.id = :categoryId
              AND f.deleted = false
            """)
    Page<FoodDto> findFoodByCategoryId(@Param("categoryId") Integer categoryId, Pageable pageable);


}
