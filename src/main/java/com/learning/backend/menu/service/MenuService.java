package com.learning.backend.menu.service;

import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.menu.dto.CategoryFilterRequest;
import com.learning.backend.menu.dto.CategoryRequest;
import com.learning.backend.menu.dto.CategoryResponse;
import com.learning.backend.menu.dto.MenuItemRequest;
import com.learning.backend.menu.dto.MenuItemResponse;
import com.learning.backend.menu.entity.MenuItemStatus;
import com.learning.backend.menu.repository.CategorySpecification;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.Pageable;

/**
 * Hợp đồng nghiệp vụ của phân hệ Thực đơn (Bắt đầu từ đơn giản nhất: lấy List
 * thuần).
 */
public interface MenuService {

    List<CategoryResponse> getCategories();

    PageResponse<MenuItemResponse> getAllMenuItems(Pageable pageable);

    PageResponse<MenuItemResponse> searchMenuItems(String keyword, Long categoryId, BigDecimal minPrice,
            BigDecimal maxPrice, MenuItemStatus status, Pageable pageable);

    PageResponse<MenuItemResponse> getAllMenuItemsByStatus(MenuItemStatus status, Pageable pageable);

    MenuItemResponse getMenuItemDetail(Long id);

    PageResponse<MenuItemResponse> getMenuItemsByCategory(Long categoryId, Pageable pageable);

    PageResponse<CategoryResponse> searchCategories(CategoryFilterRequest filter, Pageable pageable);

    MenuItemResponse createMenuItem(MenuItemRequest request);

    MenuItemResponse updateMenuItem(Long id, MenuItemRequest request);

    MenuItemResponse updateMenuItemStatus(Long id, MenuItemStatus status);

    void deleteMenuItem(Long id);

    CategoryResponse createCategory(CategoryRequest request);

    CategoryResponse updateCategory(Long id, CategoryRequest request);

    void deleteCategory(Long id);
}
