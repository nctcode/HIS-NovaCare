package com.hospital.labservice.client;

import com.hospital.labservice.config.FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "NOTIFICATION-SERVICE", configuration = FeignConfig.class)
public interface NotificationServiceClient {

    // Note: We can also trigger notifications directly via endpoint, but we will primary use RabbitMQ.
    // Let's create a stub Feign Client mapping just in case we need direct HTTP alerts.
    @PostMapping("/api/v1/notifications/admin/send")
    void sendNotificationDirect(@RequestBody Map<String, Object> payload);
}
