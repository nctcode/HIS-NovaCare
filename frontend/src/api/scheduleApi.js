import axiosClient from './axiosClient';

const SCHEDULE_BASE = '/schedule';

// ========== Doctor Schedules ==========
export const scheduleApi = {
  getSchedulesByDoctorAndRange: (doctorId, from, to) =>
    axiosClient.get(`${SCHEDULE_BASE}/doctor/${doctorId}`, { params: { from, to } }),
  getSchedulesByDate: (date) =>
    axiosClient.get(`${SCHEDULE_BASE}/date`, { params: { date } }),
  getScheduleById: (id) =>
    axiosClient.get(`${SCHEDULE_BASE}/${id}`),
  createSchedule: (data) =>
    axiosClient.post(SCHEDULE_BASE, data),
  updateSchedule: (id, data) =>
    axiosClient.put(`${SCHEDULE_BASE}/${id}`, data),
  deleteSchedule: (id) =>
    axiosClient.delete(`${SCHEDULE_BASE}/${id}`),
  getAvailableSlots: (doctorId, date) =>
    axiosClient.get(`${SCHEDULE_BASE}/doctor/${doctorId}/slots`, { params: { date } }),
};

// ========== Doctor Leaves ==========
export const leaveApi = {
  getAll: () =>
    axiosClient.get(`${SCHEDULE_BASE}/leaves`),
  getLeavesByDoctorAndRange: (doctorId, from, to) =>
    axiosClient.get(`${SCHEDULE_BASE}/leaves/doctor/${doctorId}`, { params: { from, to } }),
  getLeaveById: (id) =>
    axiosClient.get(`${SCHEDULE_BASE}/leaves/${id}`),
  createLeave: (data) =>
    axiosClient.post(`${SCHEDULE_BASE}/leaves`, data),
  deleteLeave: (id) =>
    axiosClient.delete(`${SCHEDULE_BASE}/leaves/${id}`),
};

// ========== Doctors List (Identity Service) ==========
export const doctorApi = {
  getAllDoctors: () =>
    axiosClient.get('/staff/doctors'),
};
