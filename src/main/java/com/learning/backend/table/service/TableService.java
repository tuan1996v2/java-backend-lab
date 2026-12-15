package com.learning.backend.table.service;

import com.learning.backend.common.dto.PageResponse;
import com.learning.backend.table.dto.BindTableDeviceRequest;
import com.learning.backend.table.dto.CreateTableRequest;
import com.learning.backend.table.dto.TableDeviceBindingResponse;
import com.learning.backend.table.dto.TableDeviceLogResponse;
import com.learning.backend.table.dto.TableFilterRequest;
import com.learning.backend.table.dto.TableResponse;
import com.learning.backend.table.entity.TableStatus;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TableService {

    PageResponse<TableResponse> searchTables(TableFilterRequest filter, Pageable pageable);

    TableResponse getTableById(Long id, String deviceToken);

    TableResponse createTable(CreateTableRequest request);

    TableResponse updateTable(Long id, CreateTableRequest request);

    void deleteTable(Long id);

    TableResponse updateTableStatus(Long id, TableStatus status);

    TableResponse transferTable(Long fromTableId, Long toTableId);

    TableDeviceBindingResponse bindDevice(BindTableDeviceRequest request);

    TableResponse unbindDevice(Long tableId, String reason);

    List<TableDeviceLogResponse> getDeviceLogs(Long tableId);
}
