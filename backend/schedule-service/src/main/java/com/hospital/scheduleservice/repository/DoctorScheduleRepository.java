package com.hospital.scheduleservice.repository;

import com.hospital.scheduleservice.domain.DoctorSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long> {

    List<DoctorSchedule> findByDoctorIdAndWorkDateBetween(Long doctorId, LocalDate from, LocalDate to);

    List<DoctorSchedule> findByWorkDate(LocalDate workDate);

    List<DoctorSchedule> findByDoctorIdAndWorkDate(Long doctorId, LocalDate workDate);

    /**
     * Kiểm tra xem có lịch nào bị overlap không (cùng bác sĩ, cùng ngày, thời gian chồng chéo).
     * Hai khoảng thời gian [s1, e1] và [s2, e2] chồng nhau khi s1 < e2 AND s2 < e1.
     */
    @Query("""
        SELECT COUNT(s) > 0 FROM DoctorSchedule s
        WHERE s.doctorId = :doctorId
          AND s.workDate = :workDate
          AND s.startTime < :endTime
          AND s.endTime > :startTime
          AND (:excludeId IS NULL OR s.id <> :excludeId)
    """)
    boolean existsOverlappingSchedule(
            @Param("doctorId") Long doctorId,
            @Param("workDate") LocalDate workDate,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("excludeId") Long excludeId
    );

    @Modifying
    @Query("UPDATE DoctorSchedule s SET s.active = :active WHERE s.doctorId = :doctorId AND s.workDate = :workDate")
    void updateActiveByDoctorIdAndWorkDate(
            @Param("doctorId") Long doctorId,
            @Param("workDate") LocalDate workDate,
            @Param("active") boolean active
    );
}
