import http from './http';

export const getDashboardCats = () => http.get('/dashboard/cats');
export const getDashboardFeeding = () => http.get('/dashboard/feeding');
export const getDashboardRescue = () => http.get('/dashboard/rescue');
export const getDashboardAdoption = () => http.get('/dashboard/adoption');
