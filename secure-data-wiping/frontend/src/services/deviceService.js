import api from './api';

export const getDevices = (search) => api.get('/devices', { params: search ? { search } : {} });
export const getDevice = (id) => api.get(`/devices/${id}`);
export const createDevice = (payload) => api.post('/devices', payload);
export const updateDevice = (id, payload) => api.put(`/devices/${id}`, payload);
export const deleteDevice = (id) => api.delete(`/devices/${id}`);
