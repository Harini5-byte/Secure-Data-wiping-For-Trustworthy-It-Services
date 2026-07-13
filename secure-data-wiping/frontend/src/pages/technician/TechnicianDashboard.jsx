import React, { useEffect, useState } from 'react';
import Layout from '../../components/Layout.jsx';
import Loader from '../../components/Loader.jsx';
import StatCard from '../../components/StatCard.jsx';
import StatusBadge from '../../components/StatusBadge.jsx';
import { getDashboardSummary } from '../../services/dashboardService';

export default function TechnicianDashboard() {
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getDashboardSummary().then((res) => setSummary(res.data)).finally(() => setLoading(false));
  }, []);

  if (loading) return <Layout><Loader text="Loading dashboard..." /></Layout>;

  return (
    <Layout>
      <h4 className="mb-4">Technician Dashboard</h4>
      <div className="row">
        <StatCard title="My Jobs" value={summary.totalDevices} variant="primary" />
        <StatCard title="Awaiting Verification" value={summary.pendingVerification} variant="warning" />
        <StatCard title="Verified" value={summary.completedJobs} variant="success" />
        <StatCard title="Rejected" value={summary.rejectedJobs} variant="danger" />
      </div>
      <div className="card card-stat mt-2">
        <div className="card-body">
          <h6 className="mb-3">My Recent Jobs</h6>
          <table className="table table-sm">
            <thead><tr><th>Job</th><th>Device</th><th>Standard</th><th>Status</th></tr></thead>
            <tbody>
              {summary.recentTransactions?.map((j) => (
                <tr key={j.id}>
                  <td>#{j.id}</td><td>{j.deviceSerialNumber}</td><td>{j.wipeStandard}</td>
                  <td><StatusBadge status={j.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </Layout>
  );
}
