package com.example.demo.model.service;

import com.example.demo.model.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@RequiredArgsConstructor
public class RealtimeListener {
    private final SimpMessagingTemplate messages;

    @TransactionalEventListener
    public void sendSeats(SeatMessage event) {
        messages.convertAndSend("/topic/seats", event);
    }

    @TransactionalEventListener
    public void sendNotification(Notification event) {
        messages.convertAndSendToUser(event.to(), "/queue/notifications", event);
    }
}
