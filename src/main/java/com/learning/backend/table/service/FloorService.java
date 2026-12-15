package com.learning.backend.table.service;

import com.learning.backend.table.dto.FloorRequest;
import com.learning.backend.table.dto.FloorResponse;

import java.util.List;

public interface FloorService {

    List<FloorResponse> getAllFloors();

    FloorResponse createFloor(FloorRequest request);

    FloorResponse updateFloor(Long id, FloorRequest request);

    void deleteFloor(Long id);
}
