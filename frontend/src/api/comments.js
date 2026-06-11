import http from './http';

export const listComments = (catId, params) => http.get(`/cats/${catId}/comments`, { params });
export const addComment = (catId, payload) => http.post(`/cats/${catId}/comments`, payload);
export const replyComment = (commentId, payload) => http.post(`/comments/${commentId}/reply`, payload);
export const likeComment = (commentId) => http.post(`/comments/${commentId}/like`);
export const unlikeComment = (commentId) => http.delete(`/comments/${commentId}/like`);
