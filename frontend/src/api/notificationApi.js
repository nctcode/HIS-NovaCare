import api from '../services/api';

const NOTIFICATION_BASE = '/notifications';

export const notificationApi = {
  getNotifications: (params) =>
    api.get(`${NOTIFICATION_BASE}`, { params }),

  getUnreadCount: () =>
    api.get(`${NOTIFICATION_BASE}/unread-count`),

  markAsRead: (id) =>
    api.put(`${NOTIFICATION_BASE}/${id}/read`),

  markAllAsRead: () =>
    api.put(`${NOTIFICATION_BASE}/read-all`),

  deleteNotification: (id) =>
    api.delete(`${NOTIFICATION_BASE}/${id}`),

  sendManualNotification: (data) =>
    api.post(`${NOTIFICATION_BASE}/admin/send`, data),

  getAdminTemplates: () =>
    api.get(`${NOTIFICATION_BASE}/admin/templates`),
};
