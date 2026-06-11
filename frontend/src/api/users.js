import http from './http';

export const getMe = () => http.get('/users/me');
export const updateProfile = (payload) => http.put('/users/me', payload);
export const updatePassword = (payload) => http.put('/users/me/password', payload);

export const listUsers = (params) => http.get('/admin/users', { params });
export const enableUser = (id) => http.put(`/admin/users/${id}/enable`);
export const disableUser = (id) => http.put(`/admin/users/${id}/disable`);
export const updateUserRole = (id, payload) => http.put(`/admin/users/${id}/role`, payload);
