package com.learning.backend.table.entity;

import com.learning.backend.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "table_device_logs", indexes = {
        @Index(name = "idx_table_device_logs_table_id", columnList = "table_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TableDeviceLog extends BaseEntity {

    @Column(name = "table_id", nullable = false)
    private Long tableId;

    @Column(name = "table_code", nullable = false, length = 30)
    private String tableCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TableDeviceAction action;

    @Column(name = "device_id", length = 100)
    private String deviceId;

    @Column(name = "device_name", length = 100)
    private String deviceName;

    @Column(name = "previous_device_id", length = 100)
    private String previousDeviceId;

    @Column(name = "actor_user_id")
    private Long actorUserId;

    @Column(name = "actor_username", length = 50)
    private String actorUsername;

    @Column(name = "actor_name", length = 100)
    private String actorName;

    @Column(name = "actor_staff_code", length = 6)
    private String actorStaffCode;

    @Column(length = 300)
    private String note;
}
