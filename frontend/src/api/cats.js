import http from './http';

export const listCats = (params) => http.get('/cats', { params });
export const getCat = (id) => http.get(`/cats/${id}`);
export const reportCat = (payload) => http.post('/cats/report', payload);
export const uploadCatPhotos = (id, formData) =>
  http.post(`/cats/${id}/photos`, formData, { headers: { 'Content-Type': 'multipart/form-data' } });

export const listMyReports = (params) => http.get('/cat-reports/me', { params });
export const adminListReports = (params) => http.get('/admin/cat-reports', { params });
export const adminApproveReport = (id) => http.post(`/admin/cat-reports/${id}/approve`);
export const adminRejectReport = (id, payload) => http.post(`/admin/cat-reports/${id}/reject`, payload);

export const adminUpdateCat = (id, payload) => http.put(`/admin/cats/${id}`, payload);
