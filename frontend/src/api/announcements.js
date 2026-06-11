import http from './http';

export const listAnnouncements = (params) => http.get('/announcements', { params });
export const getAnnouncement = (id) => http.get(`/announcements/${id}`);
export const adminCreateAnnouncement = (payload) => http.post('/admin/announcements', payload);
export const adminUpdateAnnouncement = (id, payload) =>
  http.put(`/admin/announcements/${id}`, payload);
export const adminDeleteAnnouncement = (id) => http.delete(`/admin/announcements/${id}`);
