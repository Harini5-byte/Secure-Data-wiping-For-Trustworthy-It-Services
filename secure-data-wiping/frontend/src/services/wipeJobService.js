import api from './api';

export const submitWipeJob = (payload) => api.post('/wipe-jobs', payload);
export const executeWipeJob = (id) => api.post(`/wipe-jobs/${id}/execute`);
export const getAllWipeJobs = (status) => api.get('/wipe-jobs', { params: status ? { status } : {} });
export const getMyWipeJobs = () => api.get('/wipe-jobs/mine');
export const getWipeJob = (id) => api.get(`/wipe-jobs/${id}`);
