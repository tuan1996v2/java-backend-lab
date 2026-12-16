package com.learning.backend.table.service.impl;

import com.learning.backend.auth.entity.Role;
import com.learning.backend.auth.entity.User;
import com.learning.backend.auth.repository.UserRepository;
import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.common.exception.BusinessException;
import com.learning.backend.common.exception.ResourceNotFoundException;
import com.learning.backend.order.entity.Order;
import com.learning.backend.order.entity.OrderStatus;
import com.learning.backend.order.repository.OrderRepository;
import com.learning.backend.table.dto.BindTableDeviceRequest;
import com.learning.backend.table.dto.CreateTableRequest;
import com.learning.backend.table.dto.TableDeviceBindingResponse;
import com.learning.backend.table.dto.TableDeviceLogResponse;
import com.learning.backend.table.dto.TableFilterRequest;
import com.learning.backend.table.dto.TableResponse;
import com.learning.backend.table.entity.DiningTable;
import com.learning.backend.table.entity.TableDeviceAction;
import com.learning.backend.table.entity.TableDeviceLog;
import com.learning.backend.table.entity.TableStatus;
import com.learning.backend.table.repository.TableDeviceLogRepository;
import com.learning.backend.table.repository.TableRepository;
import com.learning.backend.table.repository.TableSpecification;
import com.learning.backend.table.service.TableService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TableServiceImpl implements TableService {

    private final TableRepository tableRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final TableDeviceLogRepository tableDeviceLogRepository;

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
                .deviceBound(table.getBoundDeviceId() != null && !table.getBoundDeviceId().isBlank())
                .boundDeviceId(table.getBoundDeviceId())
                .boundDeviceName(table.getBoundDeviceName())
                .boundByName(table.getBoundByName())
                .boundAt(table.getBoundAt())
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
    public TableResponse getTableById(Long id, String deviceToken) {
        DiningTable table = tableRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn với id: " + id));
        if (!isStaffAuthenticated() && table.getDeviceToken() != null) {
            if (deviceToken == null || deviceToken.isBlank()) {
                throw new BusinessException(
                        "Thiếu header X-Device-Token của thiết bị iPad tại bàn",
                        HttpStatus.UNAUTHORIZED);
            }
            if (!deviceToken.equals(table.getDeviceToken())) {
                throw new BusinessException(
                        "Token thiết bị không hợp lệ hoặc đã bị thu hồi khỏi bàn này",
                        HttpStatus.UNAUTHORIZED);
            }
        }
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
        clearDeviceBinding(table);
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

    @Override
    @Transactional
    public TableDeviceBindingResponse bindDevice(BindTableDeviceRequest request) {
        String staffCode = request.getStaffCode().trim();
        User actor = userRepository.findByStaffCodeAndDeletedFalse(staffCode)
                .orElseThrow(() -> new BusinessException("Mã nhân viên không hợp lệ", HttpStatus.UNAUTHORIZED));
        if (!actor.isActive()) {
            throw new BusinessException("Tài khoản nhân viên đang bị khóa", HttpStatus.FORBIDDEN);
        }
        if (actor.getRole() == Role.STAFF) {
            throw new BusinessException("Tài khoản chưa được phân quyền không thể gắn thiết bị bàn",
                    HttpStatus.FORBIDDEN);
        }

        String tableCode = request.getTableCode().trim().toUpperCase();
        DiningTable table = tableRepository.findByCodeIgnoreCaseAndDeletedFalse(tableCode)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn với mã: " + tableCode));

        String deviceId = request.getDeviceId().trim();
        String deviceName = request.getDeviceName() != null && !request.getDeviceName().isBlank()
                ? request.getDeviceName().trim()
                : deviceId;

        boolean isManagerOrAdmin = actor.getRole() == Role.ADMIN || actor.getRole() == Role.MANAGER;

        // 1. Nếu thiết bị này đang gắn ở bàn khác -> kiểm tra an toàn và tự động gỡ khỏi bàn cũ
        DiningTable existingOtherTable = tableRepository.findByBoundDeviceIdAndDeletedFalse(deviceId).orElse(null);
        if (existingOtherTable != null && !existingOtherTable.getId().equals(table.getId())) {
            boolean oldTableHasOpenOrder = orderRepository
                    .findFirstByTableIdAndStatusAndDeletedFalseOrderByIdDesc(existingOtherTable.getId(), OrderStatus.OPEN)
                    .isPresent();
            if ((existingOtherTable.getStatus() == TableStatus.OCCUPIED || oldTableHasOpenOrder) && !isManagerOrAdmin) {
                throw new BusinessException(
                        "Thiết bị đang gắn cho bàn " + existingOtherTable.getCode()
                                + " (đang có khách), chỉ Quản lý hoặc Chủ mới được chuyển sang bàn khác",
                        HttpStatus.CONFLICT);
            }
            String prevId = existingOtherTable.getBoundDeviceId();
            clearDeviceBinding(existingOtherTable);
            tableRepository.saveAndFlush(existingOtherTable);
            recordDeviceLog(existingOtherTable, TableDeviceAction.AUTO_UNBIND, null, null, prevId, actor,
                    "Tự động gỡ vì thiết bị chuyển sang bàn " + table.getCode());
        }

        // 2. Kiểm tra bàn đích đã có thiết bị khác gắn chưa (khóa 1-1)
        TableDeviceAction action;
        String previousDeviceId = table.getBoundDeviceId();
        if (previousDeviceId == null || previousDeviceId.isBlank()) {
            action = TableDeviceAction.BIND;
        } else if (previousDeviceId.equals(deviceId)) {
            action = TableDeviceAction.REBIND;
        } else {
            if (!request.isForce()) {
                String currentDeviceLabel = table.getBoundDeviceName() != null
                        ? table.getBoundDeviceName()
                        : previousDeviceId;
                throw new BusinessException(
                        "Bàn " + table.getCode() + " đang được gắn với thiết bị (" + currentDeviceLabel
                                + "). Nhờ Quản lý thu hồi thiết bị cũ hoặc bật thay thế khẩn cấp",
                        HttpStatus.CONFLICT);
            }
            if (!isManagerOrAdmin) {
                throw new BusinessException(
                        "Chỉ Quản lý hoặc Chủ nhà hàng mới có quyền thay thế iPad đang gắn trên bàn",
                        HttpStatus.FORBIDDEN);
            }
            action = TableDeviceAction.FORCE_TAKEOVER;
        }

        String newToken = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();
        table.setBoundDeviceId(deviceId);
        table.setBoundDeviceName(deviceName);
        table.setDeviceToken(newToken);
        table.setBoundByUserId(actor.getId());
        table.setBoundByName(actor.getFullName());
        table.setBoundAt(now);
        DiningTable saved = tableRepository.save(table);

        recordDeviceLog(saved, action, deviceId, deviceName, previousDeviceId, actor,
                action == TableDeviceAction.FORCE_TAKEOVER ? "Thay thế thiết bị cũ & thu hồi token cũ" : null);

        Order activeOrder = orderRepository
                .findFirstByTableIdAndStatusAndDeletedFalseOrderByIdDesc(saved.getId(), OrderStatus.OPEN)
                .orElse(null);

        return TableDeviceBindingResponse.builder()
                .tableId(saved.getId())
                .tableCode(saved.getCode())
                .tableName(saved.getName())
                .area(saved.getArea())
                .capacity(saved.getCapacity())
                .status(saved.getStatus())
                .statusLabel(saved.getStatus() != null ? saved.getStatus().getLabel() : null)
                .activeOrderId(activeOrder != null ? activeOrder.getId() : null)
                .paymentRequested(activeOrder != null && activeOrder.isPaymentRequested())
                .deviceId(saved.getBoundDeviceId())
                .deviceName(saved.getBoundDeviceName())
                .deviceToken(saved.getDeviceToken())
                .boundByStaffCode(actor.getStaffCode())
                .boundByName(actor.getFullName())
                .boundAt(now)
                .build();
    }

    @Override
    @Transactional
    public TableResponse unbindDevice(Long tableId, String reason) {
        DiningTable table = tableRepository.findByIdAndDeletedFalse(tableId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bàn với id: " + tableId));
        if (table.getBoundDeviceId() == null || table.getBoundDeviceId().isBlank()) {
            throw new BusinessException("Bàn " + table.getCode() + " hiện chưa gắn thiết bị nào", HttpStatus.CONFLICT);
        }

        String previousDeviceId = table.getBoundDeviceId();
        String previousDeviceName = table.getBoundDeviceName();
        User actor = getCurrentAuthenticatedUser();

        clearDeviceBinding(table);
        DiningTable saved = tableRepository.save(table);

        recordDeviceLog(saved, TableDeviceAction.UNBIND, null, previousDeviceName, previousDeviceId, actor,
                reason != null && !reason.isBlank() ? reason.trim() : "Quản lý thu hồi thiết bị");

        Order activeOrder = orderRepository
                .findFirstByTableIdAndStatusAndDeletedFalseOrderByIdDesc(saved.getId(), OrderStatus.OPEN)
                .orElse(null);
        return toResponse(saved, activeOrder);
    }

    @Override
    public List<TableDeviceLogResponse> getDeviceLogs(Long tableId) {
        List<TableDeviceLog> logs = tableId != null
                ? tableDeviceLogRepository.findByTableIdAndDeletedFalseOrderByIdDesc(tableId)
                : tableDeviceLogRepository.findTop50ByDeletedFalseOrderByIdDesc();
        return logs.stream()
                .map(log -> TableDeviceLogResponse.builder()
                        .id(log.getId())
                        .tableId(log.getTableId())
                        .tableCode(log.getTableCode())
                        .action(log.getAction())
                        .actionLabel(log.getAction() != null ? log.getAction().getLabel() : null)
                        .deviceId(log.getDeviceId())
                        .deviceName(log.getDeviceName())
                        .previousDeviceId(log.getPreviousDeviceId())
                        .actorUserId(log.getActorUserId())
                        .actorUsername(log.getActorUsername())
                        .actorName(log.getActorName())
                        .actorStaffCode(log.getActorStaffCode())
                        .note(log.getNote())
                        .createdAt(log.getCreatedAt())
                        .build())
                .toList();
    }

    private void clearDeviceBinding(DiningTable table) {
        table.setBoundDeviceId(null);
        table.setBoundDeviceName(null);
        table.setDeviceToken(null);
        table.setBoundByUserId(null);
        table.setBoundByName(null);
        table.setBoundAt(null);
    }

    private void recordDeviceLog(DiningTable table, TableDeviceAction action, String deviceId,
            String deviceName, String previousDeviceId, User actor, String note) {
        TableDeviceLog log = TableDeviceLog.builder()
                .tableId(table.getId())
                .tableCode(table.getCode())
                .action(action)
                .deviceId(deviceId)
                .deviceName(deviceName)
                .previousDeviceId(previousDeviceId)
                .actorUserId(actor != null ? actor.getId() : null)
                .actorUsername(actor != null ? actor.getUsername() : null)
                .actorName(actor != null ? actor.getFullName() : null)
                .actorStaffCode(actor != null ? actor.getStaffCode() : null)
                .note(note)
                .build();
        tableDeviceLogRepository.save(log);
    }

    private User getCurrentAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return userRepository.findByUsernameAndDeletedFalse(auth.getName().trim().toLowerCase()).orElse(null);
    }

    private boolean isStaffAuthenticated() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken);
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
