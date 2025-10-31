package com.ntsa.rubyservice.controller;

import com.ntsa.rubyservice.service.NotificationService;
import com.ntsa.rubyservice.web.dto.UpdateOrderStatusDto;
import com.ntsa.rubyservice.web.dto.UpdateOrderStatusResponseDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ntsa")
public class NTSANotificationController {

    private static final Logger log = LoggerFactory.getLogger(NTSANotificationController.class);

    @Autowired
    private NotificationService notificationService;

    @PostMapping("/notification")
    public ResponseEntity<UpdateOrderStatusResponseDto> sendNotification(@RequestBody UpdateOrderStatusDto requestData) {
        try {
            log.info("Received notification request: {}", requestData);
            UpdateOrderStatusResponseDto result = notificationService.processUpdateOrderStatus(requestData);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("Error calling NTSA notification service", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("NTSA SOAP Client is running");
    }
}

