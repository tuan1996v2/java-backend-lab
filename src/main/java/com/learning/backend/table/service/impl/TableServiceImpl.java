package com.learning.backend.table.service.impl;

import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.common.exception.BusinessException;
import com.learning.backend.common.exception.ResourceNotFoundException;
import com.learning.backend.order.entity.Order;
import com.learning.backend.order.entity.OrderStatus;
import com.learning.backend.order.repository.OrderRepository;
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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TableServiceImpl implements TableService {

    private final TableRepository tableRepository;
    private final OrderRepository orderRepository;

    private TableResponse toResponse(DiningTable table, Order activeOrder) {
        return TableResponse.builder()
                .id(table.getId())
                .code(table.getCode())
                .name(table.getName())
                .area(table.getArea())
                .capacity(table.getCapacity())
                .status(table.getStatus())
                .statusLabel(table.getStatus() != null ? table.getStatus().getLabel() : null)
                .activeOrderId(activeOrder != null ? activeOrder.getId() : null)
                .paymentRequested(activeOrder != null && activeOrder.isPaymentRequested())
                .build();
    }

    @Override
    public PageResponse<TableResponse> searchTables(TableFilterRequest filter, Pageable pageable) {
        Specification<DiningTable> spec = TableSpecification.filter(filter);
        Page<DiningTable> tablePage = tableRepository.findAll(spec, pageable);
        List<Long> tableIds = tablePage.getContent().stream().map(DiningTable::getId).toList();
        Map<Long, Order> openOrdersByTable = tableIds.isEmpty()
                ? Map.of()
                : orderRepository.findByStatusAndDeletedFalseAndTableIdIn(OrderStatus.OPEN, tableIds)
                        .stream()
                        .collect(Collectors.toMap(Order::getTableId, Function.identity(), (first, second) -> second));

        Page<TableResponse> page = tablePage.map(table -> toResponse(table, openOrdersByTable.get(table.getId())));
        return PageResponse.from(page);
    }

    @Override
    public TableResponse getTableById(Long id) {
        DiningTable table = tableRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn với id: " + id));
        Order activeOrder = orderRepository
                .findFirstByTableIdAndStatusAndDeletedFalseOrderByIdDesc(id, OrderStatus.OPEN)
                .orElse(null);
        return toResponse(table, activeOrder);
    }

    @Override
    @Transactional
    public TableResponse createTable(CreateTableRequest request) {
        String code = request.getCode().trim().toUpperCase();
        boolean exists = tableRepository.existsByCodeIgnoreCaseAndDeletedFalse(code);
        if (exists) {
            throw new BusinessException("Mã bàn đã tồn tại: " + code, HttpStatus.CONFLICT);
        }
        DiningTable table = DiningTable.builder()
                .code(code)
                .name(request.getName().trim())
                .area(request.getArea().trim())
                .capacity(request.getCapacity())
                .status(TableStatus.AVAILABLE)
                .build();
        DiningTable saved = tableRepository.save(table);
        return toResponse(saved, null);
    }

    @Override
    @Transactional
    public TableResponse updateTable(Long id, CreateTableRequest request) {
        DiningTable table = tableRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn với id: " + id));
        String code = request.getCode().trim().toUpperCase();
        if (tableRepository.existsByCodeIgnoreCaseAndDeletedFalseAndIdNot(code, id)) {
            throw new BusinessException("Mã bàn đã tồn tại: " + code, HttpStatus.CONFLICT);
        }
        table.setCode(code);
        table.setName(request.getName().trim());
        table.setArea(request.getArea().trim());
        table.setCapacity(request.getCapacity());
        DiningTable saved = tableRepository.save(table);
        Order activeOrder = orderRepository
                .findFirstByTableIdAndStatusAndDeletedFalseOrderByIdDesc(id, OrderStatus.OPEN)
                .orElse(null);
        return toResponse(saved, activeOrder);
    }

    @Override
    @Transactional
    public void deleteTable(Long id) {
        DiningTable table = tableRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn với id: " + id));
        boolean hasOpenOrder = orderRepository
                .findFirstByTableIdAndStatusAndDeletedFalseOrderByIdDesc(id, OrderStatus.OPEN)
                .isPresent();
        if (table.getStatus() == TableStatus.OCCUPIED || hasOpenOrder) {
            throw new BusinessException("Bàn đang có khách hoặc đơn hàng chưa thanh toán, không thể xóa",
                    HttpStatus.CONFLICT);
        }
        table.setDeleted(true);
        tableRepository.save(table);
    }

    @Override
    @Transactional
    public TableResponse updateTableStatus(Long id, TableStatus nextStatus) {
        DiningTable table = tableRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn với id: " + id));

        boolean isManagerOrAdmin = hasAnyRole("ROLE_ADMIN", "ROLE_MANAGER");
        boolean involvesLock = table.getStatus() == TableStatus.LOCKED || nextStatus == TableStatus.LOCKED;
        if (involvesLock && !isManagerOrAdmin) {
            throw new AccessDeniedException("Chỉ Quản lý hoặc Chủ nhà hàng mới có quyền khóa/mở khóa bàn");
        }

        Order activeOrder = orderRepository
                .findFirstByTableIdAndStatusAndDeletedFalseOrderByIdDesc(id, OrderStatus.OPEN)
                .orElse(null);
        if (activeOrder != null && nextStatus != TableStatus.OCCUPIED) {
            throw new BusinessException(
                    "Bàn đang có đơn hàng chưa thanh toán (#" + activeOrder.getOrderCode() + ")",
                    HttpStatus.CONFLICT);
        }

        table.setStatus(nextStatus);
        DiningTable saved = tableRepository.save(table);
        return toResponse(saved, activeOrder);
    }

    @Override
    @Transactional
    public TableResponse transferTable(Long fromTableId, Long toTableId) {
        if (fromTableId.equals(toTableId)) {
            throw new BusinessException("Bàn chuyển đến phải khác bàn hiện tại", HttpStatus.BAD_REQUEST);
        }

        DiningTable fromTable = tableRepository.findByIdAndDeletedFalse(fromTableId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn nguồn với id: " + fromTableId));
        DiningTable toTable = tableRepository.findByIdAndDeletedFalse(toTableId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn đích với id: " + toTableId));

        if (toTable.getStatus() == TableStatus.LOCKED) {
            throw new BusinessException("Bàn đích đang bị khóa, không thể chuyển đến", HttpStatus.CONFLICT);
        }
        if (toTable.getStatus() != TableStatus.AVAILABLE) {
            throw new BusinessException(
                    "Bàn đích không ở trạng thái trống (" + toTable.getStatus().getLabel() + ")",
                    HttpStatus.CONFLICT);
        }
        boolean toTableHasOpenOrder = orderRepository
                .findFirstByTableIdAndStatusAndDeletedFalseOrderByIdDesc(toTableId, OrderStatus.OPEN)
                .isPresent();
        if (toTableHasOpenOrder) {
            throw new BusinessException("Bàn đích đang có đơn hàng chưa thanh toán", HttpStatus.CONFLICT);
        }

        Order activeOrder = orderRepository
                .findFirstByTableIdAndStatusAndDeletedFalseOrderByIdDesc(fromTableId, OrderStatus.OPEN)
                .orElseThrow(() -> new BusinessException(
                        "Bàn nguồn hiện không có đơn hàng đang mở để chuyển",
                        HttpStatus.CONFLICT));

        activeOrder.setTableId(toTableId);
        orderRepository.save(activeOrder);

        fromTable.setStatus(TableStatus.AVAILABLE);
        toTable.setStatus(TableStatus.OCCUPIED);
        tableRepository.saveAll(List.of(fromTable, toTable));

        return toResponse(toTable, activeOrder);
    }

    private boolean hasAnyRole(String... expectedRoles) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            return false;
        }
        for (String role : expectedRoles) {
            if (auth.getAuthorities().stream().anyMatch(a -> role.equals(a.getAuthority()))) {
                return true;
            }
        }
        return false;
    }
}
