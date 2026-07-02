import api from './api';

const APPOINTMENT_BASE = '/appointments';

export const appointmentApi = {
  // Create a new appointment
  createAppointment: (data) =>
    api.post(APPOINTMENT_BASE, data),

  // Get appointments for a specific patient
  getPatientAppointments: (patientId) =>
    api.get(`${APPOINTMENT_BASE}/patient/${patientId}`),

  // Get appointments for a doctor on a specific date
  getDoctorAppointments: (doctorId, date) =>
    api.get(`${APPOINTMENT_BASE}/doctor/${doctorId}`, { params: { date } }),

  // Get all appointments on a specific date (for Receptionists/Admins)
  getAppointmentsByDate: (date) =>
    api.get(`${APPOINTMENT_BASE}/date`, { params: { date } }),

  // Update status (Confirm, Check-in, Complete, etc.)
  updateStatus: (id, status) =>
    api.put(`${APPOINTMENT_BASE}/${id}/status`, { status }),

  // Cancel appointment (Patient self or staff)
  cancelAppointment: (id) =>
    api.delete(`${APPOINTMENT_BASE}/${id}`),

  // Get detailed appointment by ID
  getById: (id) =>
    api.get(`${APPOINTMENT_BASE}/${id}`),
};

export default appointmentApi;
