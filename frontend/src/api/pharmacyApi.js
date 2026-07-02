import axiosClient from '../services/api';

const PHARMACY_BASE = '/pharmacy';

export const pharmacyApi = {
  dispensePrescription: (data) =>
    axiosClient.post(`${PHARMACY_BASE}/dispense`, data),

  getDispenseHistory: (prescriptionId) =>
    axiosClient.get(`${PHARMACY_BASE}/dispense/prescription/${prescriptionId}`),

  getMedicineInventory: (medicineId) =>
    axiosClient.get(`${PHARMACY_BASE}/inventory/medicine/${medicineId}`),

  getLowStockMedicines: (threshold = 50) =>
    axiosClient.get(`${PHARMACY_BASE}/inventory/low-stock`, { params: { threshold } }),

  getExpiringMedicines: (days = 30) =>
    axiosClient.get(`${PHARMACY_BASE}/inventory/expiring`, { params: { days } }),

  receiveBatch: (data) =>
    axiosClient.post(`${PHARMACY_BASE}/inventory/receive`, data),

  getAllMedicines: () =>
    axiosClient.get(`${PHARMACY_BASE}/medicines`),
};
