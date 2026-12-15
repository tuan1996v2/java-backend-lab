package com.learning.backend.table.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransferTableRequest {

    @NotNull(message = "Bàn đích không được để trống")
    private Long toTableId;
}
