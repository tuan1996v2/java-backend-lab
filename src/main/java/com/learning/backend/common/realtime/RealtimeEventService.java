package com.learning.backend.common.realtime;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@Slf4j
public class RealtimeEventService {

    public static final String CHANNEL_ALL = "ALL";
    public static final String CHANNEL_KITCHEN = "KITCHEN";
    public static final String CHANNEL_CASHIER = "CASHIER";

    private record Subscriber(String channel, SseEmitter emitter) {
    }

    private final List<Subscriber> subscribers = new CopyOnWriteArrayList<>();

    public SseEmitter subscribe(String channel) {
        String normalized = (channel == null || channel.isBlank()) ? CHANNEL_ALL : channel.trim().toUpperCase();
        SseEmitter emitter = new SseEmitter(0L);
        Subscriber sub = new Subscriber(normalized, emitter);
        subscribers.add(sub);

        emitter.onCompletion(() -> subscribers.remove(sub));
        emitter.onTimeout(() -> subscribers.remove(sub));
        emitter.onError(ex -> subscribers.remove(sub));

        try {
            emitter.send(SseEmitter.event()
                    .name("CONNECTED")
                    .data(Map.of("channel", normalized, "timestamp", LocalDateTime.now().toString())));
        } catch (IOException ex) {
            subscribers.remove(sub);
        }
        return emitter;
    }

    public void publish(String channel, String eventName, Object payload) {
        for (Subscriber sub : subscribers) {
            if (!CHANNEL_ALL.equals(sub.channel()) && !sub.channel().equals(channel)) {
                continue;
            }
            try {
                sub.emitter().send(SseEmitter.event()
                        .name(eventName)
                        .data(payload));
            } catch (IOException ex) {
                subscribers.remove(sub);
                log.debug("Removed closed SSE subscriber on channel {}", sub.channel());
            }
        }
    }
}
