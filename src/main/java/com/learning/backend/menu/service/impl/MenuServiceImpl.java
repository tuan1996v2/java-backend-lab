package com.learning.backend.menu.service.impl;

import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.common.exception.BusinessException;
import com.learning.backend.common.exception.ResourceNotFoundException;
import com.learning.backend.menu.dto.CategoryFilterRequest;
import com.learning.backend.menu.dto.CategoryRequest;
import com.learning.backend.menu.dto.CategoryResponse;
import com.learning.backend.menu.dto.MenuItemRequest;
import com.learning.backend.menu.dto.MenuItemResponse;
import com.learning.backend.menu.entity.Category;
import com.learning.backend.menu.entity.MenuItem;
import com.learning.backend.menu.entity.MenuItemStatus;
import com.learning.backend.menu.mapper.MenuItemMapper;
import com.learning.backend.menu.repository.CategoryRepository;
import com.learning.backend.menu.repository.CategorySpecification;
import com.learning.backend.menu.repository.MenuItemRepository;
import com.learning.backend.menu.repository.MenuItemSpecification;
import com.learning.backend.menu.service.MenuService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MenuServiceImpl implements MenuService {

    private static final Long DEFAULT_BRANCH_ID = 1L;

    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;
    private final MenuItemMapper menuItemMapper;

    /** Hàm mẫu: Lấy danh sách danh mục */
    @Override
    public List<CategoryResponse> getCategories() {
        return categoryRepository
                .findByBranchIdAndActiveTrueAndDeletedFalseOrderBySortOrderAsc(DEFAULT_BRANCH_ID)
                .stream()
                .map(menuItemMapper::toCategoryResponse)
                .toList();
    }

    /**
     * BÀI NHỎ 1 (Nấc 1 — Lấy List món ăn thuần):
     * - Ngữ cảnh App Mobile: Khách vừa quét QR mở màn hình "Thực đơn" lần đầu, App
     * cần tải danh sách món ăn để hiển thị lên FlatList.
     * - Yêu cầu cụ thể:
     * 1. Lấy toàn bộ bản ghi `MenuItem` từ DB thông qua
     * `menuItemRepository.findAll()`.
     * 2. Chuyển đổi từng `MenuItem` (Entity DB thô) sang `MenuItemResponse` (JSON
     * phẳng cho Mobile) bằng `menuItemMapper::toResponse`.
     * 3. Trả về `List<MenuItemResponse>`.
     * - Ví dụ luồng dữ liệu:
     * + DB đang có 10 `MenuItem` (`MON-001` Phở Bò, `MON-006` Lẩu Thái...)
     * + Đầu ra: List 10 JSON `{ id, categoryId, categoryName: "Món chính", code:
     * "MON-001", name: "Phở Bò...", statusLabel: "Còn món", ... }`
     * - Công cụ / Cú pháp Java (giống hệt `getCategories()` ở trên):
     * `menuItemRepository.findAll().stream().map(menuItemMapper::toResponse).toList()`
     */
    @Override
    public PageResponse<MenuItemResponse> getAllMenuItems(Pageable pageable) {
        Page<MenuItemResponse> page = menuItemRepository.findByDeletedFalse(pageable).map(menuItemMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    public PageResponse<MenuItemResponse> getAllMenuItemsByStatus(MenuItemStatus status, Pageable pageable) {
        Page<MenuItemResponse> page = menuItemRepository.findByStatusAndDeletedFalse(status, pageable)
                .map(menuItemMapper::toResponse);
        return PageResponse.from(page);
    }

    /** Hàm xem chi tiết 1 món (code bạn đã tự viết chuẩn 100%) */
    @Override
    public MenuItemResponse getMenuItemDetail(Long id) {
        MenuItem item = menuItemRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy món ăn với id: " + id));
        return menuItemMapper.toResponse(item);
    }

    /**
     * BÀI TẬP NẤC 2.2 (Phần 2/3 — Service lọc món theo danh mục):
     * - Ngữ cảnh App Mobile: Trả danh sách món thuộc 1 danh mục khi khách bấm tab
     * lọc.
     * - Yêu cầu cụ thể:
     * 1. Gọi `menuItemRepository.findByCategoryIdAndDeletedFalse(categoryId)`
     * 2. Chuyển sang `List<MenuItemResponse>` bằng
     * `.stream().map(menuItemMapper::toResponse).toList()` và trả về.
     * - Ví dụ luồng dữ liệu: `categoryId = 2L` -> trả 3 món ("Phở Bò", "Cơm Chiên",
     * "Bò Lúc Lắc").
     * - Công cụ: `menuItemRepository.findByCategoryIdAndDeletedFalse(categoryId)` +
     * `.stream().map(menuItemMapper::toResponse).toList()`.
     */
    @Override
    public PageResponse<MenuItemResponse> getMenuItemsByCategory(Long categoryId, Pageable pageable) {
        // TODO: Gọi repository và map sang MenuItemResponse
        if (categoryId == null) {
            return PageResponse.from(Page.empty(pageable));
        }
        Page<MenuItemResponse> list = menuItemRepository.findByCategoryIdAndDeletedFalse(categoryId, pageable)
                .map(menuItemMapper::toResponse);
        return PageResponse.from(list);
    }

    /**
     * BÀI TẬP NẤC 3 (Cơm — Tạo món ăn mới, ghi dữ liệu xuống DB):
     * - Ngữ cảnh App Mobile: Quản lý bấm nút "Lưu món mới" trên màn hình Thêm món.
     * - Yêu cầu cụ thể:
     * 1. Gắn `@Override` và `@Transactional` (bắt buộc để ghi đè `readOnly = true`
     * ở đầu class, cho phép `INSERT`).
     * 2. Kiểm tra trùng mã món: gọi
     * `menuItemRepository.existsByCodeIgnoreCaseAndDeletedFalse(request.getCode())`
     * -> nếu `true`, ném `new BusinessException("Mã món đã tồn tại: " +
     * request.getCode(), HttpStatus.CONFLICT)`.
     * 3. Tìm danh mục theo `request.getCategoryId()`: gọi
     * `categoryRepository.findById(request.getCategoryId())`
     * -> nếu không có, `.orElseThrow(() -> new ResourceNotFoundException("Không tìm
     * thấy danh mục với id: " + request.getCategoryId()))`.
     * 4. Chuyển `request` sang Entity bằng `menuItemMapper.toEntity(request)`, gắn
     * `category` bằng `item.setCategory(category)`.
     * 5. Lưu xuống DB bằng `MenuItem saved = menuItemRepository.save(item);` rồi
     * trả về `menuItemMapper.toResponse(saved)`.
     * - Ví dụ luồng dữ liệu:
     * + Input: `MenuItemRequest(categoryId=4, code="MON-011", name="Trà Sữa Trân
     * Châu", price=35000, ...)`
     * + Output: `MenuItemResponse` có `id=11`, `categoryName="Đồ uống"`,
     * `statusLabel="Còn món"`.
     * - Công cụ: `@Transactional`, `BusinessException(..., HttpStatus.CONFLICT)`,
     * `ResourceNotFoundException`,
     * `menuItemMapper.toEntity(request)`, `menuItemRepository.save(item)`.
     */
    // TODO (Nấc 3): Tự viết hàm `createMenuItem(MenuItemRequest request)` tại đây
    @Override
    @Transactional
    public MenuItemResponse createMenuItem(MenuItemRequest item) {
        if (menuItemRepository.existsByCodeIgnoreCaseAndDeletedFalse(item.getCode())) {
            throw new BusinessException("Mã món đã tồn tại: " + item.getCode(), HttpStatus.CONFLICT);
        }
        Category category = categoryRepository.findById(item.getCategoryId()).orElseThrow(
                () -> new ResourceNotFoundException("Không tìm thấy danh mục với id: " + item.getCategoryId()));
        MenuItem menuItem = menuItemMapper.toEntity(item);
        menuItem.setCategory(category);
        MenuItem saved = menuItemRepository.save(menuItem);
        return menuItemMapper.toResponse(saved);

    }

    @Override
    public PageResponse<MenuItemResponse> searchMenuItems(String keyword, Long categoryId, BigDecimal minPrice,
            BigDecimal maxPrice, MenuItemStatus status, Pageable pageable) {
        Specification<MenuItem> spec = MenuItemSpecification.filter(keyword, categoryId, minPrice, maxPrice, status);
        Page<MenuItemResponse> page = menuItemRepository.findAll(spec, pageable).map(menuItemMapper::toResponse);
        return PageResponse.from(page);
    }

    @Override
    public PageResponse<CategoryResponse> searchCategories(CategoryFilterRequest filter, Pageable pageable) {
        Specification<Category> spec = CategorySpecification.filter(filter);
        Page<CategoryResponse> page = categoryRepository.findAll(spec, pageable)
                .map(menuItemMapper::toCategoryResponse);
        return PageResponse.from(page);
    }

    @Override
    @Transactional
    public MenuItemResponse updateMenuItem(Long id, MenuItemRequest request) {
        MenuItem existing = menuItemRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy món ăn với id: " + id));
        String code = request.getCode().trim().toUpperCase();
        if (menuItemRepository.existsByCodeIgnoreCaseAndDeletedFalseAndIdNot(code, id)) {
            throw new BusinessException("Mã món đã tồn tại: " + code, HttpStatus.CONFLICT);
        }
        Category category = categoryRepository.findByIdAndDeletedFalse(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Không tìm thấy danh mục với id: " + request.getCategoryId()));
        existing.setCategory(category);
        existing.setCode(code);
        existing.setName(request.getName().trim());
        existing.setPrice(request.getPrice());
        existing.setImageUrl(request.getImageUrl());
        existing.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            existing.setStatus(request.getStatus());
        }
        return menuItemMapper.toResponse(menuItemRepository.save(existing));
    }

    @Override
    @Transactional
    public MenuItemResponse updateMenuItemStatus(Long id, MenuItemStatus status) {
        MenuItem existing = menuItemRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy món ăn với id: " + id));
        existing.setStatus(status);
        return menuItemMapper.toResponse(menuItemRepository.save(existing));
    }

    @Override
    @Transactional
    public void deleteMenuItem(Long id) {
        MenuItem existing = menuItemRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy món ăn với id: " + id));
        existing.setDeleted(true);
        menuItemRepository.save(existing);
    }

    @Override
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        String name = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndDeletedFalse(name)) {
            throw new BusinessException("Danh mục đã tồn tại: " + name, HttpStatus.CONFLICT);
        }
        Category category = Category.builder()
                .name(name)
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
                .active(request.isActive())
                .build();
        return menuItemMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục với id: " + id));
        String name = request.getName().trim();
        if (categoryRepository.existsByNameIgnoreCaseAndDeletedFalseAndIdNot(name, id)) {
            throw new BusinessException("Danh mục đã tồn tại: " + name, HttpStatus.CONFLICT);
        }
        category.setName(name);
        if (request.getSortOrder() != null) {
            category.setSortOrder(request.getSortOrder());
        }
        category.setActive(request.isActive());
        return menuItemMapper.toCategoryResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục với id: " + id));
        long count = menuItemRepository.countByCategoryIdAndDeletedFalse(id);
        if (count > 0) {
            throw new BusinessException(
                    "Danh mục '" + category.getName() + "' đang có " + count + " món ăn, vui lòng chuyển hoặc xóa món trước",
                    HttpStatus.CONFLICT);
        }
        category.setDeleted(true);
        categoryRepository.save(category);
    }
}
