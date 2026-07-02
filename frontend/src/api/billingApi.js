import api from '../services/api';

const BILLING_BASE = '/billing';

export const billingApi = {
  getPatientInvoices: (patientId) =>
    api.get(`${BILLING_BASE}/invoices/patient/${patientId}`),

  getInvoiceById: (id) =>
    api.get(`${BILLING_BASE}/invoices/${id}`),

  getInvoicesByStatus: (status) =>
    api.get(`${BILLING_BASE}/invoices/status/${status}`),

  getOverdueInvoices: () =>
    api.get(`${BILLING_BASE}/invoices/overdue`),

  filterInvoices: (params) =>
    api.get(`${BILLING_BASE}/invoices/filter`, { params }),

  processPayment: (data) =>
    api.post(`${BILLING_BASE}/payments`, data),

  applyDepositToInvoice: (invoiceId, amount) =>
    api.post(`${BILLING_BASE}/invoices/${invoiceId}/apply-deposit`, null, { params: { amount } }),

  cancelInvoice: (id) =>
    api.delete(`${BILLING_BASE}/invoices/${id}`),

  createDeposit: (data) =>
    api.post(`${BILLING_BASE}/deposits`, data),

  getPatientDeposits: (patientId) =>
    api.get(`${BILLING_BASE}/deposits/patient/${patientId}`),

  refundDeposit: (id) =>
    api.post(`${BILLING_BASE}/deposits/${id}/refund`),

  triggerOverdueCheck: () =>
    api.post(`${BILLING_BASE}/admin/trigger-overdue`),
};
