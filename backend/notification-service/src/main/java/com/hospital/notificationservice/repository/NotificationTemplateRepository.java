package com.hospital.notificationservice.repository;

import com.hospital.notificationservice.domain.NotificationChannel;
import com.hospital.notificationservice.domain.NotificationTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationTemplateRepository extends JpaRepository<NotificationTemplate, Long> {

    Optional<NotificationTemplate> findByTemplateCode(String templateCode);

    Optional<NotificationTemplate> findByTemplateCodeAndActiveTrue(String templateCode);

    List<NotificationTemplate> findByActiveTrue();

    List<NotificationTemplate> findByChannelAndActiveTrue(NotificationChannel channel);
}
