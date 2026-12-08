package com.learning.backend.table.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateTableRequest {

    @NotBlank(message = "Mã bàn không được để trống")
    private String code;

    @NotBlank(message = "Tên bàn không được để trống")
    private String name;

    @NotBlank(message = "Khu vực không được để trống")
    private String area;

    @NotNull(message = "Số ghế là bắt buộc")
    @Min(value = 1, message = "Số ghế tối thiểu là 1")
    private Integer capacity;
}
