import http from './http';

export const listAdoptionPosts = (params) => http.get('/adoption/posts', { params });
export const createAdoptionPost = (payload) => http.post('/adoption/posts', payload);
export const closeAdoptionPost = (id) => http.put(`/adoption/posts/${id}/close`);

export const applyAdoptionPost = (id, payload) => http.post(`/adoption/posts/${id}/apply`, payload);

export const listMyAdoptionApplications = (params) => http.get('/adoption/applications/me', { params });
export const listAdoptionApplications = (params) => http.get('/adoption/applications', { params });
export const reviewAdoptionApplication = (id, payload) => http.post(`/adoption/applications/${id}/review`, payload);

export const listAdoptionReviews = (params) => http.get('/adoption/reviews', { params });

