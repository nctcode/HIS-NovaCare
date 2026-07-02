package com.hospital.notificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TemplateResponse {
    private Long id;
    private String templateCode;
    private String name;
    private String channel;
    private String subjectTemplate;
    private String bodyTemplate;
    private String variables;
    private Boolean active;
}
