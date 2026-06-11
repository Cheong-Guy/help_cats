import http from './http';

export const listTasks = (params) => http.get('/tasks', { params });
export const adminCreateTask = (payload) => http.post('/admin/tasks', payload);
export const claimTask = (id) => http.post(`/tasks/${id}/claim`);
export const adminReviewTask = (id, payload) => http.post(`/admin/tasks/${id}/review`, payload);
export const completeTask = (id, payload) => http.post(`/tasks/${id}/complete`, payload);
