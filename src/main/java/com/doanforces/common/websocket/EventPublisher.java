package com.doanforces.common.websocket;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventPublisher<T> implements Publisher<Event<T>> {
    private final SimpMessagingTemplate messagingTemplate;
    @Override
    public void publish(Event<T> data) {
        messagingTemplate.convertAndSend("/topic/event", data);
    }
}
