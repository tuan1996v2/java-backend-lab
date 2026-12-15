package com.learning.backend.table.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FloorRequest {

    @NotBlank(message = "Mã tầng không được để trống")
    @Size(max = 20, message = "Mã tầng tối đa 20 ký tự")
    private String code;

    @NotBlank(message = "Tên tầng không được để trống")
    @Size(max = 50, message = "Tên tầng tối đa 50 ký tự")
    private String name;

    @Min(value = 0, message = "Thứ tự phải >= 0")
    private Integer sortOrder = 0;
}
