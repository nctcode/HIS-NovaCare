import axiosClient from '../services/api';

const EMR_BASE = '/emr';

export const emrApi = {
  createEncounter: (data) =>
    axiosClient.post(`${EMR_BASE}/encounters`, data),

  completeEncounter: (id) =>
    axiosClient.put(`${EMR_BASE}/encounters/${id}/complete`),

  getPatientEncounters: (patientId) =>
    axiosClient.get(`${EMR_BASE}/encounters/patient/${patientId}`),

  getDoctorEncounters: (doctorId, from, to) =>
    axiosClient.get(`${EMR_BASE}/encounters/doctor/${doctorId}`, { params: { from, to } }),

  getEncounterById: (id) =>
    axiosClient.get(`${EMR_BASE}/encounters/${id}`),

  addVitalSigns: (encounterId, data) =>
    axiosClient.post(`${EMR_BASE}/encounters/${encounterId}/vitals`, data),

  addDiagnosis: (encounterId, data) =>
    axiosClient.post(`${EMR_BASE}/encounters/${encounterId}/diagnoses`, data),

  updatePrimaryDiagnosis: (diagnosisId) =>
    axiosClient.put(`${EMR_BASE}/diagnoses/${diagnosisId}/primary`),

  addClinicalNote: (encounterId, data) =>
    axiosClient.post(`${EMR_BASE}/encounters/${encounterId}/notes`, data),
};
