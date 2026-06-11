import http from './http';

export const listOperationLogs = (params) => http.get('/admin/logs', { params });

export const listSystemConfigs = () => http.get('/admin/system-configs');
export const saveSystemConfig = (payload) => http.post('/admin/system-configs', payload);
export const deleteSystemConfig = (configKey) =>
  http.delete('/admin/system-configs', { params: { configKey } });
