package com.learning.backend.table.service.impl;

import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.common.exception.BusinessException;
import com.learning.backend.table.dto.CreateTableRequest;
import com.learning.backend.table.dto.TableFilterRequest;
import com.learning.backend.table.dto.TableResponse;
import com.learning.backend.table.entity.DiningTable;
import com.learning.backend.table.entity.TableStatus;
import com.learning.backend.table.repository.TableRepository;
import com.learning.backend.table.repository.TableSpecification;
import com.learning.backend.table.service.TableService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TableServiceImpl implements TableService {

    private final TableRepository tableRepository;

    /**
     * BÀI TẬP BÀN ĂN (Phần 2/3 — Service gọi Specification + Pageable):
     * - Ngữ cảnh App Mobile: Trả danh sách bàn ăn đã lọc + phân trang về cho màn
     * hình Sơ đồ bàn.
     * - Yêu cầu cụ thể:
     * 1. Tạo `Specification<DiningTable> spec = TableSpecification.filter(filter);`
     * 2. Gọi `tableRepository.findAll(spec, pageable).map(this::toResponse)`
     * 3. Bọc kết quả vào `PageResponse.from(...)` và trả về.
     * - Ví dụ luồng dữ liệu: `filter={area: "Tầng 1"}`, `pageable={page: 0, size:
     * 10}` -> `PageResponse<TableResponse>`.
     * - Công cụ: `TableSpecification.filter(filter)`,
     * `tableRepository.findAll(spec, pageable)`, `this::toResponse`,
     * `PageResponse.from(...)`.
     */
    // TODO 3: Implement `searchTables(TableFilterRequest filter, Pageable
    // pageable)` tại đây

    private TableResponse toResponse(DiningTable table) {
        return TableResponse.builder()
                .id(table.getId())
                .code(table.getCode())
                .name(table.getName())
                .area(table.getArea())
                .capacity(table.getCapacity())
                .status(table.getStatus())
                .statusLabel(table.getStatus() != null ? table.getStatus().getLabel() : null)
                .build();
    }

    @Override
    public PageResponse<TableResponse> searchTables(TableFilterRequest filter, Pageable pageable) {
        Specification<DiningTable> spec = TableSpecification.filter(filter);
        Page<TableResponse> page = tableRepository.findAll(spec, pageable).map(i -> toResponse(i));
        return PageResponse.from(page);

    }

    // TODO 3 (Luyện tập Table): Implement `createTable(CreateTableRequest request)`
    // (nhớ `@Override` và `@Transactional`)
    // 1. Check trùng `code` -> `BusinessException("Mã bàn đã tồn tại: " +
    // request.getCode(), HttpStatus.CONFLICT)`
    // 2. Tạo `DiningTable` (status mặc định `TableStatus.AVAILABLE`), `save(...)`,
    // trả về `toResponse(...)`.
    @Override
    @Transactional
    public TableResponse createTable(CreateTableRequest request) {
        Boolean check = tableRepository.existsByCodeIgnoreCaseAndDeletedFalse(request.getCode());
        if (check) {
            throw new BusinessException("Mã bàn đã tồn tại: " + request.getCode(), HttpStatus.CONFLICT);
        }
        DiningTable table = DiningTable.builder()
                .code(request.getCode())
                .name(request.getName())
                .area(request.getArea())
                .capacity(request.getCapacity())
                .status(TableStatus.AVAILABLE)
                .build();
        DiningTable saved = tableRepository.save(table);
        return toResponse(saved);
    }

}
