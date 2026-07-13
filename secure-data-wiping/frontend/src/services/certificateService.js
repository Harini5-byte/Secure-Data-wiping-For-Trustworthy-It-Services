import api from './api';

export const getCertificates = () => api.get('/certificates');
export const getCertificateByJob = (jobId) => api.get(`/certificates/job/${jobId}`);
export const downloadCertificatePdf = (id) =>
  api.get(`/certificates/${id}/pdf`, { responseType: 'blob' });
