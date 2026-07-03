package com.hospital.risservice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ImagingStudyRequest {
    @NotBlank(message = "Study UID is required")
    private String studyUid;

    private LocalDateTime studyDate;
    private String studyDescription;
    private Integer seriesCount;
    private Integer imageCount;
    private String dicomPath;
    private String pacsUid;
    private Long storageSize;
}
