import http from './http';

export const listFeedingPoints = () => http.get('/feeding/points');
export const createFeedingPoint = (payload) => http.post('/feeding/points', payload);
export const updateFeedingPoint = (id, payload) => http.put(`/feeding/points/${id}`, payload);

export const listFeedingTasks = (params) => http.get('/feeding/tasks', { params });
export const createFeedingTask = (payload) => http.post('/feeding/tasks', payload);
export const claimFeedingTask = (id) => http.post(`/feeding/tasks/${id}/claim`);
export const completeFeedingTask = (id) => http.post(`/feeding/tasks/${id}/complete`);

export const listFeedingRecords = (params) => http.get('/feeding/records', { params });
export const createFeedingRecord = (payload) => http.post('/feeding/records', payload);

export const listInventoryItems = () => http.get('/feeding/inventory/items');
export const createInventoryItem = (payload) => http.post('/feeding/inventory/items', payload);
export const createInventoryFlow = (id, payload) => http.post(`/feeding/inventory/items/${id}/flows`, payload);
export const listInventoryFlows = (params) => http.get('/feeding/inventory/flows', { params });

