import api from '../services/api';

const LAB_BASE = '/lab';

export const labApi = {
  createLabOrder: (data) =>
    api.post(`${LAB_BASE}/orders`, data),

  getLabOrdersByEncounter: (encounterId) =>
    api.get(`${LAB_BASE}/orders/encounter/${encounterId}`),

  getLabOrdersByPatient: (patientId) =>
    api.get(`${LAB_BASE}/orders/patient/${patientId}`),

  getLabOrderById: (id) =>
    api.get(`${LAB_BASE}/orders/${id}`),

  filterLabOrders: (params) =>
    api.get(`${LAB_BASE}/orders/filter`, { params }),

  collectSample: (id, data) =>
    api.put(`${LAB_BASE}/orders/${id}/collect`, data),

  startProcessing: (id) =>
    api.put(`${LAB_BASE}/orders/${id}/process`),

  submitResult: (id, data) =>
    api.post(`${LAB_BASE}/orders/${id}/results`, data),

  cancelLabOrder: (id) =>
    api.delete(`${LAB_BASE}/orders/${id}`),

  getTestCatalog: (query) =>
    api.get(`${LAB_BASE}/catalog`, { params: { query } }),

  addTestToCatalog: (data) =>
    api.post(`${LAB_BASE}/catalog`, data),
};
