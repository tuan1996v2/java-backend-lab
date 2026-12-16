package com.learning.backend.common.realtime;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/realtime")
@RequiredArgsConstructor
@Tag(name = "Realtime (SSE)", description = "Luồng thông báo thời gian thực cho Bếp, Thu ngân và Phục vụ")
public class RealtimeController {

    private final RealtimeEventService realtimeEventService;

    @Operation(summary = "Đăng ký nhận thông báo real-time (SSE) theo kênh ALL / KITCHEN / CASHIER")
    @GetMapping(value = "/subscribe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CASHIER', 'CHEF', 'WAITER')")
    public SseEmitter subscribe(@RequestParam(defaultValue = "ALL") String channel) {
        return realtimeEventService.subscribe(channel);
    }
}
