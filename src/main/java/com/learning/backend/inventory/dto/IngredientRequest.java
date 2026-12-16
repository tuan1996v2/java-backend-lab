package com.learning.backend.inventory.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class IngredientRequest {

    @NotBlank(message = "Mã nguyên liệu không được để trống")
    @Size(max = 30, message = "Mã nguyên liệu tối đa 30 ký tự")
    private String code;

    @NotBlank(message = "Tên nguyên liệu không được để trống")
    @Size(max = 150, message = "Tên nguyên liệu tối đa 150 ký tự")
    private String name;

    @NotBlank(message = "Đơn vị tính không được để trống")
    @Size(max = 30, message = "Đơn vị tối đa 30 ký tự")
    private String unit;

    @NotNull(message = "Số lượng tồn kho không được để trống")
    @DecimalMin(value = "0.0", message = "Số lượng phải >= 0")
    private BigDecimal quantity;

    @NotNull(message = "Ngưỡng cảnh báo không được để trống")
    @DecimalMin(value = "0.0", message = "Ngưỡng cảnh báo phải >= 0")
    private BigDecimal minThreshold;

    @NotNull(message = "Giá nhập không được để trống")
    @DecimalMin(value = "0.0", message = "Giá nhập phải >= 0")
    private BigDecimal costPrice;
}
