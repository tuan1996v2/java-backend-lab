package com.learning.backend.table.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BindTableDeviceRequest {

    @NotBlank(message = "Mã bàn không được để trống")
    @Size(max = 30, message = "Mã bàn tối đa 30 ký tự")
    private String tableCode;

    @NotBlank(message = "Mã nhân viên không được để trống")
    @Pattern(regexp = "\\d{6}", message = "Mã nhân viên phải gồm 6 chữ số")
    private String staffCode;

    @NotBlank(message = "Mã thiết bị (deviceId) không được để trống")
    @Size(max = 100, message = "Mã thiết bị tối đa 100 ký tự")
    private String deviceId;

    @Size(max = 100, message = "Tên thiết bị tối đa 100 ký tự")
    private String deviceName;

    /** Nếu bàn đang gắn máy khác, chỉ Quản lý/Chủ mới được bật force = true để thay thế */
    private boolean force = false;
}
