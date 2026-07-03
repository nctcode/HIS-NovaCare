import api from '../services/api';

const RIS_BASE = '/ris';

export const risApi = {
  createImagingOrder: (data) =>
    api.post(`${RIS_BASE}/orders`, data),

  getOrdersByEncounter: (encounterId) =>
    api.get(`${RIS_BASE}/orders/encounter/${encounterId}`),

  getOrdersByPatient: (patientId) =>
    api.get(`${RIS_BASE}/orders/patient/${patientId}`),

  getOrderById: (id) =>
    api.get(`${RIS_BASE}/orders/${id}`),

  filterOrders: (params) =>
    api.get(`${RIS_BASE}/orders/filter`, { params }),

  scheduleOrder: (id, data) =>
    api.put(`${RIS_BASE}/orders/${id}/schedule`, data),

  startAcquisition: (id) =>
    api.put(`${RIS_BASE}/orders/${id}/start`),

  associateStudy: (id, data) =>
    api.post(`${RIS_BASE}/orders/${id}/study`, data),

  completeOrder: (id) =>
    api.put(`${RIS_BASE}/orders/${id}/complete`),

  createReport: (id, data) =>
    api.post(`${RIS_BASE}/orders/${id}/report`, data),

  submitReport: (id) =>
    api.put(`${RIS_BASE}/reports/${id}/submit`),

  validateReport: (id) =>
    api.put(`${RIS_BASE}/reports/${id}/validate`),

  cancelOrder: (id) =>
    api.delete(`${RIS_BASE}/orders/${id}`),

  getModalities: () =>
    api.get(`${RIS_BASE}/modalities`),

  createModality: (data) =>
    api.post(`${RIS_BASE}/modalities`, data),
};
