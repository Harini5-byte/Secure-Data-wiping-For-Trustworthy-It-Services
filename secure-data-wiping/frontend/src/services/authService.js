import api from './api';

export const login = (username, password) => api.post('/auth/login', { username, password });
export const register = (payload) => api.post('/auth/register', payload);
