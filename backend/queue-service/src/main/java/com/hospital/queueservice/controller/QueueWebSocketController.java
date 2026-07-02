package com.hospital.queueservice.controller;

import com.hospital.queueservice.dto.QueueUpdateMessage;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;

@Controller
public class QueueWebSocketController {

    @MessageMapping("/queue/update")
    @SendTo("/topic/queue/{doctorId}")
    public QueueUpdateMessage sendQueueUpdate(
            @DestinationVariable Long doctorId,
            QueueUpdateMessage message) {
        return message;
    }
}
