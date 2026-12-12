
package com.neerumarga.neerumarga_api.service;

import com.neerumarga.neerumarga_api.dto.AlertMessage;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class AlertService {

    private final SimpMessagingTemplate messagingTemplate;

    public AlertService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void sendAlert(AlertMessage alert) {

        messagingTemplate.convertAndSend(
                "/topic/alerts",
                alert
        );
    }
}
