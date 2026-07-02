import api from './api';

const MASTER_BASE = '/master';

// ========== Departments ==========
export const departmentApi = {
  getAll: (query = '') =>
    api.get(`${MASTER_BASE}/departments`, { params: query ? { query } : {} }),
  getAllActive: () =>
    api.get(`${MASTER_BASE}/departments/active`),
  getById: (id) =>
    api.get(`${MASTER_BASE}/departments/${id}`),
  create: (data) =>
    api.post(`${MASTER_BASE}/departments`, data),
  update: (id, data) =>
    api.put(`${MASTER_BASE}/departments/${id}`, data),
  delete: (id) =>
    api.delete(`${MASTER_BASE}/departments/${id}`),
};

// ========== Rooms ==========
export const roomApi = {
  getAll: (query = '') =>
    api.get(`${MASTER_BASE}/rooms`, { params: query ? { query } : {} }),
  getAllActive: () =>
    api.get(`${MASTER_BASE}/rooms/active`),
  getById: (id) =>
    api.get(`${MASTER_BASE}/rooms/${id}`),
  create: (data) =>
    api.post(`${MASTER_BASE}/rooms`, data),
  update: (id, data) =>
    api.put(`${MASTER_BASE}/rooms/${id}`, data),
  delete: (id) =>
    api.delete(`${MASTER_BASE}/rooms/${id}`),
};

// ========== Specialties ==========
export const specialtyApi = {
  getAll: (query = '') =>
    api.get(`${MASTER_BASE}/specialties`, { params: query ? { query } : {} }),
  getById: (id) =>
    api.get(`${MASTER_BASE}/specialties/${id}`),
  create: (data) =>
    api.post(`${MASTER_BASE}/specialties`, data),
  update: (id, data) =>
    api.put(`${MASTER_BASE}/specialties/${id}`, data),
  delete: (id) =>
    api.delete(`${MASTER_BASE}/specialties/${id}`),
};

// ========== ICD-10 Codes ==========
export const icd10Api = {
  getAll: (query = '') =>
    api.get(`${MASTER_BASE}/icd10`, { params: query ? { query } : {} }),
  getById: (id) =>
    api.get(`${MASTER_BASE}/icd10/${id}`),
  create: (data) =>
    api.post(`${MASTER_BASE}/icd10`, data),
  update: (id, data) =>
    api.put(`${MASTER_BASE}/icd10/${id}`, data),
  delete: (id) =>
    api.delete(`${MASTER_BASE}/icd10/${id}`),
};

// ========== Service Catalogs ==========
export const serviceCatalogApi = {
  getAll: (query = '') =>
    api.get(`${MASTER_BASE}/services`, { params: query ? { query } : {} }),
  getAllActive: () =>
    api.get(`${MASTER_BASE}/services/active`),
  getById: (id) =>
    api.get(`${MASTER_BASE}/services/${id}`),
  create: (data) =>
    api.post(`${MASTER_BASE}/services`, data),
  update: (id, data) =>
    api.put(`${MASTER_BASE}/services/${id}`, data),
  delete: (id) =>
    api.delete(`${MASTER_BASE}/services/${id}`),
};

// ========== Medicines ==========
export const medicineApi = {
  getAll: (query = '') =>
    api.get(`${MASTER_BASE}/medicines`, { params: query ? { query } : {} }),
  getAllActive: () =>
    api.get(`${MASTER_BASE}/medicines/active`),
  getById: (id) =>
    api.get(`${MASTER_BASE}/medicines/${id}`),
  create: (data) =>
    api.post(`${MASTER_BASE}/medicines`, data),
  update: (id, data) =>
    api.put(`${MASTER_BASE}/medicines/${id}`, data),
  delete: (id) =>
    api.delete(`${MASTER_BASE}/medicines/${id}`),
};

export default {
  department: departmentApi,
  room: roomApi,
  specialty: specialtyApi,
  icd10: icd10Api,
  serviceCatalog: serviceCatalogApi,
  medicine: medicineApi,
};
