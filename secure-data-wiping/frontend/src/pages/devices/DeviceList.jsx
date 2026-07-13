import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Layout from '../../components/Layout.jsx';
import Loader from '../../components/Loader.jsx';
import StatusBadge from '../../components/StatusBadge.jsx';
import { getDevices, deleteDevice } from '../../services/deviceService';
import { useAuth } from '../../context/AuthContext.jsx';

export default function DeviceList() {
  const [devices, setDevices] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const { user } = useAuth();

  const load = (q) => {
    setLoading(true);
    getDevices(q).then((res) => setDevices(res.data)).finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const handleSearch = (e) => {
    e.preventDefault();
    load(search);
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Delete this device record?')) return;
    await deleteDevice(id);
    load(search);
  };

  return (
    <Layout>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h4 className="mb-0">Devices</h4>
        {(user.role === 'ADMIN' || user.role === 'TECHNICIAN') && (
          <Link to="/devices/new" className="btn btn-primary btn-sm">+ Register Device</Link>
        )}
      </div>

      <form className="d-flex mb-3" style={{ maxWidth: 360 }} onSubmit={handleSearch}>
        <input className="form-control me-2" placeholder="Search by type or serial number"
          value={search} onChange={(e) => setSearch(e.target.value)} />
        <button className="btn btn-outline-secondary">Search</button>
      </form>

      {loading ? <Loader /> : (
        <div className="table-responsive">
          <table className="table bg-white align-middle">
            <thead>
              <tr>
                <th>Serial No.</th><th>Type</th><th>Manufacturer / Model</th>
                <th>Capacity (GB)</th><th>Location</th><th>Status</th><th></th>
              </tr>
            </thead>
            <tbody>
              {devices.map((d) => (
                <tr key={d.id}>
                  <td>{d.serialNumber}</td>
                  <td>{d.deviceType}</td>
                  <td>{d.manufacturer} {d.model}</td>
                  <td>{d.capacityGb ?? '-'}</td>
                  <td>{d.location ?? '-'}</td>
                  <td><StatusBadge status={d.status} /></td>
                  <td className="d-flex gap-1">
                    {(user.role === 'ADMIN' || user.role === 'TECHNICIAN') && (
                      <Link to={`/devices/${d.id}/edit`} className="btn btn-sm btn-outline-secondary">Edit</Link>
                    )}
                    {user.role === 'ADMIN' && (
                      <button className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(d.id)}>Delete</button>
                    )}
                  </td>
                </tr>
              ))}
              {devices.length === 0 && (
                <tr><td colSpan={7} className="text-center text-muted">No devices found.</td></tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </Layout>
  );
}
