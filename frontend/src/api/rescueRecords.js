import http from './http';

export const createRescueRecord = (catId, payload) =>
  http.post(`/cats/${catId}/rescue-records`, payload);
export const listMyRescueRecords = (params) => http.get('/rescue-records/me', { params });
export const listCatRescueRecords = (catId, params) =>
  http.get(`/cats/${catId}/rescue-records`, { params });
