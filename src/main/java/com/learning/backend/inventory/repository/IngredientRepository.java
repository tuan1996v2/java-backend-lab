package com.learning.backend.inventory.repository;

import com.learning.backend.inventory.entity.Ingredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    List<Ingredient> findByDeletedFalseOrderByIdAsc();

    Optional<Ingredient> findByIdAndDeletedFalse(Long id);

    boolean existsByCodeIgnoreCaseAndDeletedFalse(String code);

    boolean existsByCodeIgnoreCaseAndDeletedFalseAndIdNot(String code, Long id);

    @Query("SELECT i FROM Ingredient i WHERE i.deleted = false AND i.quantity <= i.minThreshold ORDER BY i.quantity ASC")
    List<Ingredient> findLowStock();
}
