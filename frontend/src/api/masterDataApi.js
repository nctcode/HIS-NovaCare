import axiosClient from './axiosClient';

const MASTER_BASE = '/master';

// ========== Departments ==========
export const departmentApi = {
  getAll: (query = '') =>
    axiosClient.get(`${MASTER_BASE}/departments`, { params: query ? { query } : {} }),
  getAllActive: () =>
    axiosClient.get(`${MASTER_BASE}/departments/active`),
  getById: (id) =>
    axiosClient.get(`${MASTER_BASE}/departments/${id}`),
  create: (data) =>
    axiosClient.post(`${MASTER_BASE}/departments`, data),
  update: (id, data) =>
    axiosClient.put(`${MASTER_BASE}/departments/${id}`, data),
  delete: (id) =>
    axiosClient.delete(`${MASTER_BASE}/departments/${id}`),
};

// ========== Rooms ==========
export const roomApi = {
  getAll: (query = '') =>
    axiosClient.get(`${MASTER_BASE}/rooms`, { params: query ? { query } : {} }),
  getAllActive: () =>
    axiosClient.get(`${MASTER_BASE}/rooms/active`),
  getById: (id) =>
    axiosClient.get(`${MASTER_BASE}/rooms/${id}`),
  create: (data) =>
    axiosClient.post(`${MASTER_BASE}/rooms`, data),
  update: (id, data) =>
    axiosClient.put(`${MASTER_BASE}/rooms/${id}`, data),
  delete: (id) =>
    axiosClient.delete(`${MASTER_BASE}/rooms/${id}`),
};

// ========== Specialties ==========
export const specialtyApi = {
  getAll: (query = '') =>
    axiosClient.get(`${MASTER_BASE}/specialties`, { params: query ? { query } : {} }),
  getById: (id) =>
    axiosClient.get(`${MASTER_BASE}/specialties/${id}`),
  create: (data) =>
    axiosClient.post(`${MASTER_BASE}/specialties`, data),
  update: (id, data) =>
    axiosClient.put(`${MASTER_BASE}/specialties/${id}`, data),
  delete: (id) =>
    axiosClient.delete(`${MASTER_BASE}/specialties/${id}`),
};

// ========== ICD-10 Codes ==========
export const icd10Api = {
  getAll: (query = '') =>
    axiosClient.get(`${MASTER_BASE}/icd10`, { params: query ? { query } : {} }),
  getById: (id) =>
    axiosClient.get(`${MASTER_BASE}/icd10/${id}`),
  create: (data) =>
    axiosClient.post(`${MASTER_BASE}/icd10`, data),
  update: (id, data) =>
    axiosClient.put(`${MASTER_BASE}/icd10/${id}`, data),
  delete: (id) =>
    axiosClient.delete(`${MASTER_BASE}/icd10/${id}`),
};

// ========== Service Catalogs ==========
export const serviceCatalogApi = {
  getAll: (query = '') =>
    axiosClient.get(`${MASTER_BASE}/services`, { params: query ? { query } : {} }),
  getAllActive: () =>
    axiosClient.get(`${MASTER_BASE}/services/active`),
  getById: (id) =>
    axiosClient.get(`${MASTER_BASE}/services/${id}`),
  create: (data) =>
    axiosClient.post(`${MASTER_BASE}/services`, data),
  update: (id, data) =>
    axiosClient.put(`${MASTER_BASE}/services/${id}`, data),
  delete: (id) =>
    axiosClient.delete(`${MASTER_BASE}/services/${id}`),
};
