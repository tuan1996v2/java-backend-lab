package com.learning.backend.inventory.service.impl;

import com.learning.backend.common.exception.BusinessException;
import com.learning.backend.common.exception.ResourceNotFoundException;
import com.learning.backend.inventory.dto.AdjustStockRequest;
import com.learning.backend.inventory.dto.IngredientRequest;
import com.learning.backend.inventory.dto.IngredientResponse;
import com.learning.backend.inventory.entity.Ingredient;
import com.learning.backend.inventory.repository.IngredientRepository;
import com.learning.backend.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryServiceImpl implements InventoryService {

    private final IngredientRepository ingredientRepository;

    @Override
    public List<IngredientResponse> getAllIngredients() {
        return ingredientRepository.findByDeletedFalseOrderByIdAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public List<IngredientResponse> getLowStockIngredients() {
        return ingredientRepository.findLowStock()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public IngredientResponse createIngredient(IngredientRequest request) {
        String code = request.getCode().trim().toUpperCase();
        if (ingredientRepository.existsByCodeIgnoreCaseAndDeletedFalse(code)) {
            throw new BusinessException("Mã nguyên liệu đã tồn tại: " + code, HttpStatus.CONFLICT);
        }
        Ingredient ingredient = Ingredient.builder()
                .code(code)
                .name(request.getName().trim())
                .unit(request.getUnit().trim())
                .quantity(request.getQuantity())
                .minThreshold(request.getMinThreshold())
                .costPrice(request.getCostPrice())
                .build();
        return toResponse(ingredientRepository.save(ingredient));
    }

    @Override
    @Transactional
    public IngredientResponse updateIngredient(Long id, IngredientRequest request) {
        Ingredient ingredient = ingredientRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nguyên liệu với id: " + id));
        String code = request.getCode().trim().toUpperCase();
        if (ingredientRepository.existsByCodeIgnoreCaseAndDeletedFalseAndIdNot(code, id)) {
            throw new BusinessException("Mã nguyên liệu đã tồn tại: " + code, HttpStatus.CONFLICT);
        }
        ingredient.setCode(code);
        ingredient.setName(request.getName().trim());
        ingredient.setUnit(request.getUnit().trim());
        ingredient.setQuantity(request.getQuantity());
        ingredient.setMinThreshold(request.getMinThreshold());
        ingredient.setCostPrice(request.getCostPrice());
        return toResponse(ingredientRepository.save(ingredient));
    }

    @Override
    @Transactional
    public IngredientResponse adjustStock(Long id, AdjustStockRequest request) {
        Ingredient ingredient = ingredientRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nguyên liệu với id: " + id));
        BigDecimal nextQuantity = ingredient.getQuantity().add(request.getDelta());
        if (nextQuantity.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Số lượng tồn kho không đủ để xuất", HttpStatus.CONFLICT);
        }
        ingredient.setQuantity(nextQuantity);
        return toResponse(ingredientRepository.save(ingredient));
    }

    @Override
    @Transactional
    public void deleteIngredient(Long id) {
        Ingredient ingredient = ingredientRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nguyên liệu với id: " + id));
        ingredient.setDeleted(true);
        ingredientRepository.save(ingredient);
    }

    private IngredientResponse toResponse(Ingredient i) {
        boolean lowStock = i.getQuantity().compareTo(i.getMinThreshold()) <= 0;
        return IngredientResponse.builder()
                .id(i.getId())
                .code(i.getCode())
                .name(i.getName())
                .unit(i.getUnit())
                .quantity(i.getQuantity())
                .minThreshold(i.getMinThreshold())
                .costPrice(i.getCostPrice())
                .lowStock(lowStock)
                .build();
    }
}
