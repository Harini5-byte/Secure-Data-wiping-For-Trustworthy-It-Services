import React, { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import Layout from '../../components/Layout.jsx';
import { createDevice, getDevice, updateDevice } from '../../services/deviceService';

const EMPTY = {
  serialNumber: '', deviceType: 'HDD', manufacturer: '', model: '',
  capacityGb: '', location: '', assetOwner: ''
};

export default function DeviceForm() {
  const { id } = useParams();
  const isEdit = Boolean(id);
  const [form, setForm] = useState(EMPTY);
  const [error, setError] = useState('');
  const navigate = useNavigate();

  useEffect(() => {
    if (isEdit) {
      getDevice(id).then((res) => setForm(res.data));
    }
  }, [id]);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const payload = { ...form, capacityGb: form.capacityGb ? Number(form.capacityGb) : null };
      if (isEdit) {
        await updateDevice(id, payload);
      } else {
        await createDevice(payload);
      }
      navigate('/devices');
    } catch (err) {
      setError(err.response?.data?.message || 'Save failed');
    }
  };

  return (
    <Layout>
      <h4 className="mb-4">{isEdit ? 'Edit Device' : 'Register Device'}</h4>
      {error && <div className="alert alert-danger">{error}</div>}
      <form onSubmit={handleSubmit} className="card card-stat p-4" style={{ maxWidth: 600 }}>
        <div className="row">
          <div className="col-md-6 mb-3">
            <label className="form-label">Serial Number</label>
            <input name="serialNumber" className="form-control" value={form.serialNumber} onChange={handleChange} required disabled={isEdit} />
          </div>
          <div className="col-md-6 mb-3">
            <label className="form-label">Device Type</label>
            <select name="deviceType" className="form-select" value={form.deviceType} onChange={handleChange}>
              <option>HDD</option><option>SSD</option><option>LAPTOP</option>
              <option>MOBILE</option><option>USB</option><option>SERVER</option>
            </select>
          </div>
          <div className="col-md-6 mb-3">
            <label className="form-label">Manufacturer</label>
            <input name="manufacturer" className="form-control" value={form.manufacturer || ''} onChange={handleChange} />
          </div>
          <div className="col-md-6 mb-3">
            <label className="form-label">Model</label>
            <input name="model" className="form-control" value={form.model || ''} onChange={handleChange} />
          </div>
          <div className="col-md-6 mb-3">
            <label className="form-label">Capacity (GB)</label>
            <input type="number" name="capacityGb" className="form-control" value={form.capacityGb || ''} onChange={handleChange} />
          </div>
          <div className="col-md-6 mb-3">
            <label className="form-label">Location</label>
            <input name="location" className="form-control" value={form.location || ''} onChange={handleChange} />
          </div>
          <div className="col-md-12 mb-3">
            <label className="form-label">Asset Owner</label>
            <input name="assetOwner" className="form-control" value={form.assetOwner || ''} onChange={handleChange} />
          </div>
        </div>
        <button className="btn btn-primary">Save Device</button>
      </form>
    </Layout>
  );
}
