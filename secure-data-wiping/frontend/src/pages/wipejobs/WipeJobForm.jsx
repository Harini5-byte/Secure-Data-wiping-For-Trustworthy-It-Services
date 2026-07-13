import React, { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import Layout from '../../components/Layout.jsx';
import { getDevices } from '../../services/deviceService';
import { submitWipeJob } from '../../services/wipeJobService';

export default function WipeJobForm() {
  const [devices, setDevices] = useState([]);
  const [form, setForm] = useState({ deviceId: '', wipeStandard: 'NIST_800_88_PURGE', supportingNotes: '' });
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    getDevices().then((res) => setDevices(res.data));
  }, []);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await submitWipeJob({ ...form, deviceId: Number(form.deviceId) });
      navigate('/wipe-jobs');
    } catch (err) {
      setError(err.response?.data?.message || 'Submission failed');
    }
  };

  return (
    <Layout>
      <h4 className="mb-4">Submit Wipe Job</h4>
      {error && <div className="alert alert-danger">{error}</div>}
      <form onSubmit={handleSubmit} className="card card-stat p-4" style={{ maxWidth: 600 }}>
        <div className="mb-3">
          <label className="form-label">Device</label>
          <select name="deviceId" className="form-select" value={form.deviceId} onChange={handleChange} required>
            <option value="">-- Select device --</option>
            {devices.map((d) => (
              <option key={d.id} value={d.id}>{d.serialNumber} ({d.deviceType})</option>
            ))}
          </select>
        </div>
        <div className="mb-3">
          <label className="form-label">Sanitization Standard</label>
          <select name="wipeStandard" className="form-select" value={form.wipeStandard} onChange={handleChange}>
            <option value="NIST_800_88_CLEAR">NIST SP 800-88 - Clear</option>
            <option value="NIST_800_88_PURGE">NIST SP 800-88 - Purge</option>
            <option value="DOD_5220_22_M">DoD 5220.22-M (3-pass)</option>
            <option value="SINGLE_PASS_ZERO">Single-Pass Zero Fill</option>
          </select>
        </div>
        <div className="mb-3">
          <label className="form-label">Supporting Notes</label>
          <textarea name="supportingNotes" className="form-control" rows={3} value={form.supportingNotes} onChange={handleChange} />
        </div>
        <button className="btn btn-primary">Submit Job</button>
      </form>
    </Layout>
  );
}
