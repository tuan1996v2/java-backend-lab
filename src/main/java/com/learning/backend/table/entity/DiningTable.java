package com.learning.backend.table.entity;

import com.learning.backend.common.entity.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "dining_tables")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DiningTable extends BaseEntity {

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String area;

    @Column(nullable = false)
    private Integer capacity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private TableStatus status = TableStatus.AVAILABLE;

    @Column(name = "bound_device_id", unique = true, length = 100)
    private String boundDeviceId;

    @Column(name = "bound_device_name", length = 100)
    private String boundDeviceName;

    @Column(name = "device_token", length = 100)
    private String deviceToken;

    @Column(name = "bound_by_user_id")
    private Long boundByUserId;

    @Column(name = "bound_by_name", length = 100)
    private String boundByName;

    @Column(name = "bound_at")
    private LocalDateTime boundAt;
}
