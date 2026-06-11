import http from './http';

export const createDonation = (payload) => http.post('/donations', payload);
export const listMyDonations = (params) => http.get('/donations/me', { params });
export const adminListDonations = (params) => http.get('/admin/donations', { params });
export const adminUpdateDonationStatus = (id, payload) =>
  http.put(`/admin/donations/${id}/status`, payload);
