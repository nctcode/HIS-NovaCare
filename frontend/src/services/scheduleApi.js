import api from './api';

const SCHEDULE_BASE = '/schedule';

// ========== Doctor Schedules ==========
export const scheduleApi = {
  getSchedulesByDoctorAndRange: (doctorId, from, to) =>
    api.get(`${SCHEDULE_BASE}/doctor/${doctorId}`, { params: { from, to } }),
  getSchedulesByDate: (date) =>
    api.get(`${SCHEDULE_BASE}/date`, { params: { date } }),
  getScheduleById: (id) =>
    api.get(`${SCHEDULE_BASE}/${id}`),
  createSchedule: (data) =>
    api.post(SCHEDULE_BASE, data),
  updateSchedule: (id, data) =>
    api.put(`${SCHEDULE_BASE}/${id}`, data),
  deleteSchedule: (id) =>
    api.delete(`${SCHEDULE_BASE}/${id}`),
  getAvailableSlots: (doctorId, date) =>
    api.get(`${SCHEDULE_BASE}/doctor/${doctorId}/slots`, { params: { date } }),
};

// ========== Doctor Leaves ==========
export const leaveApi = {
  getAll: () =>
    api.get(`${SCHEDULE_BASE}/leaves`),
  getLeavesByDoctorAndRange: (doctorId, from, to) =>
    api.get(`${SCHEDULE_BASE}/leaves/doctor/${doctorId}`, { params: { from, to } }),
  getLeaveById: (id) =>
    api.get(`${SCHEDULE_BASE}/leaves/${id}`),
  createLeave: (data) =>
    api.post(`${SCHEDULE_BASE}/leaves`, data),
  deleteLeave: (id) =>
    api.delete(`${SCHEDULE_BASE}/leaves/${id}`),
};

// ========== Doctors List (Identity Service) ==========
export const doctorApi = {
  getAllDoctors: () =>
    api.get('/staff/doctors'),
};

export default scheduleApi;
