package com.learning.backend.table.dto;

import com.learning.backend.table.entity.TableStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTableStatusRequest {

    @NotNull(message = "Trạng thái bàn không được để trống")
    private TableStatus status;
}
