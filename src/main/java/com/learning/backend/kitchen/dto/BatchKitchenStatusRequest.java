package com.learning.backend.kitchen.dto;

import com.learning.backend.kitchen.entity.KitchenItemStatus;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BatchKitchenStatusRequest {

    @NotEmpty(message = "Danh sách món cần cập nhật không được để trống")
    private List<Long> orderItemIds;

    @NotNull(message = "Trạng thái tiếp theo là bắt buộc")
    private KitchenItemStatus status;
}
