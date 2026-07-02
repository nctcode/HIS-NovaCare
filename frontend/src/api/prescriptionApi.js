import axiosClient from '../services/api';

const PRESCRIPTION_BASE = '/prescriptions';

export const prescriptionApi = {
  createPrescription: (data) =>
    axiosClient.post(`${PRESCRIPTION_BASE}`, data),

  getPrescriptionsByEncounter: (encounterId) =>
    axiosClient.get(`${PRESCRIPTION_BASE}/encounter/${encounterId}`),

  getPrescriptionsByPatient: (patientId) =>
    axiosClient.get(`${PRESCRIPTION_BASE}/patient/${patientId}`),

  getPrescriptionsByStatus: (status) =>
    axiosClient.get(`${PRESCRIPTION_BASE}/status/${status}`),

  getPrescriptionById: (id) =>
    axiosClient.get(`${PRESCRIPTION_BASE}/${id}`),

  updatePrescriptionStatus: (id, status) =>
    axiosClient.put(`${PRESCRIPTION_BASE}/${id}/status`, null, { params: { status } }),

  cancelPrescription: (id) =>
    axiosClient.delete(`${PRESCRIPTION_BASE}/${id}`),
};
