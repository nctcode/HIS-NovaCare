import api from './api';

const QUEUE_BASE = '/queue';

export const queueApi = {
  // Create a new queue ticket (check-in) from appointment ID
  createTicket: (appointmentId) =>
    api.post(`${QUEUE_BASE}/ticket`, { appointmentId }),

  // Get active queue tickets (WAITING, CALLED, IN_PROGRESS) for doctor
  getQueueByDoctor: (doctorId) =>
    api.get(`${QUEUE_BASE}/doctor/${doctorId}`),

  // Get currently serving / called ticket for doctor
  getCurrentServing: (doctorId) =>
    api.get(`${QUEUE_BASE}/doctor/${doctorId}/current`),

  // Get waiting count for doctor
  getWaitingCount: (doctorId) =>
    api.get(`${QUEUE_BASE}/doctor/${doctorId}/waiting-count`),

  // Call next waiting ticket in queue for doctor
  callNext: (doctorId) =>
    api.put(`${QUEUE_BASE}/ticket/call`, null, { params: { doctorId } }),

  // Start exam for a ticket ID
  startExam: (ticketId) =>
    api.put(`${QUEUE_BASE}/ticket/${ticketId}/start`),

  // Complete exam for a ticket ID
  completeTicket: (ticketId) =>
    api.put(`${QUEUE_BASE}/ticket/${ticketId}/complete`),

  // Skip a ticket ID
  skipTicket: (ticketId, doctorId) =>
    api.put(`${QUEUE_BASE}/ticket/${ticketId}/skip`, null, { params: { doctorId } }),

  // Public endpoint for kiosk displays initial load (no auth needed)
  getPublicQueueState: (doctorId) =>
    api.get(`${QUEUE_BASE}/public/${doctorId}`),
};

export default queueApi;
