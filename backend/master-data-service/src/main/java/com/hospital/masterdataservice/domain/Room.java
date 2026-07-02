package com.hospital.masterdataservice.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "rooms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Room extends BaseEntity {

    @NotBlank(message = "Mã phòng không được để trống")
    @Size(max = 50, message = "Mã phòng không quá 50 ký tự")
    @Column(name = "room_code", unique = true, nullable = false, length = 50)
    private String roomCode;

    @NotBlank(message = "Tên phòng không được để trống")
    @Size(max = 255, message = "Tên phòng không quá 255 ký tự")
    @Column(name = "room_name", nullable = false)
    private String roomName;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id")
    private Department department;

    @Size(max = 20, message = "Tầng không quá 20 ký tự")
    private String floor;

    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;
}
