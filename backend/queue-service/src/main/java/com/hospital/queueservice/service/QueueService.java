package com.hospital.queueservice.service;

import com.hospital.queueservice.dto.QueueTicketResponse;

import java.util.List;

public interface QueueService {

    QueueTicketResponse createTicket(Long appointmentId);

    QueueTicketResponse callNext(Long doctorId);

    QueueTicketResponse startExam(Long doctorId, Long ticketId);

    QueueTicketResponse completeTicket(Long doctorId, Long ticketId);

    QueueTicketResponse skipTicket(Long doctorId, Long ticketId);

    List<QueueTicketResponse> getQueueByDoctor(Long doctorId);

    QueueTicketResponse getCurrentServing(Long doctorId);

    long getWaitingCount(Long doctorId);

    int getEstimatedWaitTime(Long doctorId, Long ticketId);

    void autoSkipExpiredCalledTickets();
}
