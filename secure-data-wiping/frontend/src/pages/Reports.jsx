import React, { useEffect, useState } from 'react';
import Layout from '../components/Layout.jsx';
import Loader from '../components/Loader.jsx';
import StatusBadge from '../components/StatusBadge.jsx';
import { getAllWipeJobs } from '../services/wipeJobService';

export default function Reports() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getAllWipeJobs().then((res) => setJobs(res.data)).finally(() => setLoading(false));
  }, []);

  if (loading) return <Layout><Loader /></Layout>;

  const counts = jobs.reduce((acc, j) => {
    acc[j.status] = (acc[j.status] || 0) + 1;
    return acc;
  }, {});

  return (
    <Layout>
      <h4 className="mb-4">Reports</h4>
      <div className="row mb-4">
        {Object.entries(counts).map(([status, count]) => (
          <div className="col-md-2 col-sm-4 mb-2" key={status}>
            <div className="card card-stat text-center p-2">
              <div className="small text-muted">{status}</div>
              <div className="fs-4 fw-bold">{count}</div>
            </div>
          </div>
        ))}
      </div>

      <div className="table-responsive">
        <table className="table bg-white align-middle">
          <thead>
            <tr>
              <th>Job</th><th>Device</th><th>Standard</th><th>Status</th>
              <th>Passes</th><th>Submitted</th><th>Completed</th>
            </tr>
          </thead>
          <tbody>
            {jobs.map((j) => (
              <tr key={j.id}>
                <td>#{j.id}</td>
                <td>{j.deviceSerialNumber}</td>
                <td>{j.wipeStandard}</td>
                <td><StatusBadge status={j.status} /></td>
                <td>{j.passesCompleted}</td>
                <td>{j.createdDate ? new Date(j.createdDate).toLocaleString() : '-'}</td>
                <td>{j.endTime ? new Date(j.endTime).toLocaleString() : '-'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </Layout>
  );
}
