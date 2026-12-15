package com.learning.backend.table.service.impl;

import com.learning.backend.common.exception.BusinessException;
import com.learning.backend.common.exception.ResourceNotFoundException;
import com.learning.backend.table.dto.FloorRequest;
import com.learning.backend.table.dto.FloorResponse;
import com.learning.backend.table.entity.DiningTable;
import com.learning.backend.table.entity.Floor;
import com.learning.backend.table.repository.FloorRepository;
import com.learning.backend.table.repository.TableRepository;
import com.learning.backend.table.service.FloorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FloorServiceImpl implements FloorService {

    private final FloorRepository floorRepository;
    private final TableRepository tableRepository;

    @Override
    public List<FloorResponse> getAllFloors() {
        return floorRepository.findByDeletedFalseOrderBySortOrderAscIdAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public FloorResponse createFloor(FloorRequest request) {
        String code = request.getCode().trim().toUpperCase();
        String name = request.getName().trim();

        if (floorRepository.existsByCodeIgnoreCaseAndDeletedFalse(code)) {
            throw new BusinessException("Mã tầng đã tồn tại: " + code, HttpStatus.CONFLICT);
        }
        if (floorRepository.existsByNameIgnoreCaseAndDeletedFalse(name)) {
            throw new BusinessException("Tên tầng đã tồn tại: " + name, HttpStatus.CONFLICT);
        }

        Floor floor = Floor.builder()
                .code(code)
                .name(name)
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
                .build();
        return toResponse(floorRepository.save(floor));
    }

    @Override
    @Transactional
    public FloorResponse updateFloor(Long id, FloorRequest request) {
        Floor floor = floorRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tầng với id: " + id));

        String code = request.getCode().trim().toUpperCase();
        String newName = request.getName().trim();
        String oldName = floor.getName();

        if (floorRepository.existsByCodeIgnoreCaseAndDeletedFalseAndIdNot(code, id)) {
            throw new BusinessException("Mã tầng đã tồn tại: " + code, HttpStatus.CONFLICT);
        }
        if (floorRepository.existsByNameIgnoreCaseAndDeletedFalseAndIdNot(newName, id)) {
            throw new BusinessException("Tên tầng đã tồn tại: " + newName, HttpStatus.CONFLICT);
        }

        floor.setCode(code);
        floor.setName(newName);
        if (request.getSortOrder() != null) {
            floor.setSortOrder(request.getSortOrder());
        }
        Floor saved = floorRepository.save(floor);

        if (!oldName.equalsIgnoreCase(newName)) {
            List<DiningTable> tables = tableRepository.findByAreaIgnoreCaseAndDeletedFalse(oldName);
            if (!tables.isEmpty()) {
                tables.forEach(t -> t.setArea(newName));
                tableRepository.saveAll(tables);
            }
        }
        return toResponse(saved);
    }

    @Override
    @Transactional
    public void deleteFloor(Long id) {
        Floor floor = floorRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tầng với id: " + id));

        long tableCount = tableRepository.countByAreaIgnoreCaseAndDeletedFalse(floor.getName());
        if (tableCount > 0) {
            throw new BusinessException(
                    "Tầng '" + floor.getName() + "' đang có " + tableCount + " bàn, vui lòng xóa hoặc chuyển bàn trước",
                    HttpStatus.CONFLICT);
        }

        floor.setDeleted(true);
        floorRepository.save(floor);
    }

    private FloorResponse toResponse(Floor floor) {
        long tableCount = tableRepository.countByAreaIgnoreCaseAndDeletedFalse(floor.getName());
        return FloorResponse.builder()
                .id(floor.getId())
                .code(floor.getCode())
                .name(floor.getName())
                .sortOrder(floor.getSortOrder())
                .tableCount(tableCount)
                .build();
    }
}
