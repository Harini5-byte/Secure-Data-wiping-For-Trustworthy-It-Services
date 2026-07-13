import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import Layout from '../../components/Layout.jsx';
import Loader from '../../components/Loader.jsx';
import StatusBadge from '../../components/StatusBadge.jsx';
import { getAllWipeJobs, getMyWipeJobs, executeWipeJob } from '../../services/wipeJobService';
import { useAuth } from '../../context/AuthContext.jsx';

export default function WipeJobList() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const { user } = useAuth();

  const load = () => {
    setLoading(true);
    const request = user.role === 'ADMIN' ? getAllWipeJobs() : getMyWipeJobs();
    request.then((res) => setJobs(res.data)).finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const handleExecute = async (id) => {
    setError('');
    try {
      await executeWipeJob(id);
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'Execution failed');
    }
  };

  return (
    <Layout>
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h4 className="mb-0">{user.role === 'ADMIN' ? 'All Wipe Jobs' : 'My Wipe Jobs'}</h4>
        <Link to="/wipe-jobs/new" className="btn btn-primary btn-sm">+ Submit Wipe Job</Link>
      </div>
      {error && <div className="alert alert-danger">{error}</div>}
      {loading ? <Loader /> : (
        <div className="table-responsive">
          <table className="table bg-white align-middle">
            <thead>
              <tr>
                <th>Job</th><th>Device</th><th>Standard</th><th>Passes</th>
                <th>Status</th><th>Submitted By</th><th></th>
              </tr>
            </thead>
            <tbody>
              {jobs.map((j) => (
                <tr key={j.id}>
                  <td>#{j.id}</td>
                  <td>{j.deviceSerialNumber}</td>
                  <td>{j.wipeStandard}</td>
                  <td>{j.passesCompleted}</td>
                  <td><StatusBadge status={j.status} /></td>
                  <td>{j.requestedByUsername}</td>
                  <td>
                    {j.status === 'PENDING' && (
                      <button className="btn btn-sm btn-outline-primary" onClick={() => handleExecute(j.id)}>
                        Execute Wipe
                      </button>
                    )}
                  </td>
                </tr>
              ))}
              {jobs.length === 0 && (
                <tr><td colSpan={7} className="text-center text-muted">No wipe jobs yet.</td></tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </Layout>
  );
}
