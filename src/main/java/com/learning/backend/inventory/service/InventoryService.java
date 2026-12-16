package com.learning.backend.inventory.service;

import com.learning.backend.inventory.dto.AdjustStockRequest;
import com.learning.backend.inventory.dto.IngredientRequest;
import com.learning.backend.inventory.dto.IngredientResponse;

import java.util.List;

public interface InventoryService {

    List<IngredientResponse> getAllIngredients();

    List<IngredientResponse> getLowStockIngredients();

    IngredientResponse createIngredient(IngredientRequest request);

    IngredientResponse updateIngredient(Long id, IngredientRequest request);

    IngredientResponse adjustStock(Long id, AdjustStockRequest request);

    void deleteIngredient(Long id);
}
