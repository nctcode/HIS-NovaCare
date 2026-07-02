package com.hospital.notificationservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TemplateRenderRequest {

    @NotBlank(message = "Template code is required")
    private String templateCode;

    private Map<String, Object> variables;
}
