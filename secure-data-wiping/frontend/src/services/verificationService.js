import api from './api';

export const getVerificationQueue = () => api.get('/verification/queue');
export const verifyJob = (jobId, payload) => api.put(`/verification/${jobId}`, payload);
