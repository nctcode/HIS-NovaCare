package com.hospital.queueservice.repository;

import com.hospital.queueservice.domain.QueueStatus;
import com.hospital.queueservice.domain.QueueTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface QueueTicketRepository extends JpaRepository<QueueTicket, Long> {

    List<QueueTicket> findByDoctorIdAndQueueStatusInOrderByPriorityAscCreatedAtAsc(
            Long doctorId, List<QueueStatus> statuses);

    Optional<QueueTicket> findByAppointmentId(Long appointmentId);

    boolean existsByAppointmentId(Long appointmentId);

    List<QueueTicket> findByDoctorIdAndQueueStatus(Long doctorId, QueueStatus status);

    long countByDoctorIdAndQueueStatus(Long doctorId, QueueStatus status);

    @Query("SELECT q.ticketNumber FROM QueueTicket q WHERE q.ticketNumber LIKE :prefix% ORDER BY q.ticketNumber DESC LIMIT 1")
    Optional<String> findTopTicketByPrefix(@Param("prefix") String prefix);

    List<QueueTicket> findByQueueStatusAndCalledTimeBefore(QueueStatus status, LocalDateTime threshold);
}
