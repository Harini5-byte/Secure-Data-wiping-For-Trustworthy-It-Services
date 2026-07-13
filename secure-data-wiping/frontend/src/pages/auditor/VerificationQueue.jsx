import React, { useEffect, useState } from 'react';
import Layout from '../../components/Layout.jsx';
import Loader from '../../components/Loader.jsx';
import { getVerificationQueue, verifyJob } from '../../services/verificationService';

export default function VerificationQueue() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [remarksMap, setRemarksMap] = useState({});
  const [error, setError] = useState('');

  const load = () => {
    setLoading(true);
    getVerificationQueue().then((res) => setJobs(res.data)).finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const handleDecision = async (jobId, decision) => {
    setError('');
    try {
      await verifyJob(jobId, { decision, remarks: remarksMap[jobId] || '' });
      load();
    } catch (err) {
      setError(err.response?.data?.message || 'Verification failed');
    }
  };

  return (
    <Layout>
      <h4 className="mb-4">Verification Queue</h4>
      {error && <div className="alert alert-danger">{error}</div>}
      {loading ? <Loader /> : (
        jobs.length === 0 ? (
          <div className="text-muted">No jobs are currently awaiting verification.</div>
        ) : (
          <div className="table-responsive">
            <table className="table bg-white align-middle">
              <thead>
                <tr>
                  <th>Job</th><th>Device</th><th>Standard</th><th>Passes</th>
                  <th>Pre-Wipe Hash</th><th>Remarks</th><th>Action</th>
                </tr>
              </thead>
              <tbody>
                {jobs.map((j) => (
                  <tr key={j.id}>
                    <td>#{j.id}</td>
                    <td>{j.deviceSerialNumber}</td>
                    <td>{j.wipeStandard}</td>
                    <td>{j.passesCompleted}</td>
                    <td className="hash-text" style={{ maxWidth: 160 }}>{j.preWipeHash}</td>
                    <td>
                      <input
                        className="form-control form-control-sm"
                        placeholder="Optional remarks"
                        onChange={(e) => setRemarksMap({ ...remarksMap, [j.id]: e.target.value })}
                      />
                    </td>
                    <td className="d-flex gap-1">
                      <button className="btn btn-success btn-sm" onClick={() => handleDecision(j.id, 'APPROVED')}>Approve</button>
                      <button className="btn btn-danger btn-sm" onClick={() => handleDecision(j.id, 'REJECTED')}>Reject</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )
      )}
    </Layout>
  );
}
