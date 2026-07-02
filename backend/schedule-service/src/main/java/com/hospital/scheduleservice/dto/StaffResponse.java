package com.hospital.scheduleservice.dto;

import lombok.Data;
import java.time.LocalDate;

@Data
public class StaffResponse {
    private Long profileId;
    private String fullName;
    private String username;
    private String email;
    private String department;
    private String roomId;
    private String practitionerLicense;
    private LocalDate startDate;
}
