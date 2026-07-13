import React, { useEffect, useState } from 'react';
import Layout from '../../components/Layout.jsx';
import Loader from '../../components/Loader.jsx';
import StatCard from '../../components/StatCard.jsx';
import StatusBadge from '../../components/StatusBadge.jsx';
import { getDashboardSummary } from '../../services/dashboardService';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, CartesianGrid } from 'recharts';

export default function AdminDashboard() {
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getDashboardSummary().then((res) => setSummary(res.data)).finally(() => setLoading(false));
  }, []);

  if (loading) return <Layout><Loader text="Loading dashboard..." /></Layout>;

  const chartData = Object.entries(summary?.jobsByStandard || {}).map(([standard, count]) => ({ standard, count }));

  return (
    <Layout>
      <h4 className="mb-4">Administrator Dashboard</h4>
      <div className="row">
        <StatCard title="Total Users" value={summary.totalUsers} variant="primary" />
        <StatCard title="Total Devices" value={summary.totalDevices} variant="info" />
        <StatCard title="Pending Verification" value={summary.pendingVerification} variant="warning" />
        <StatCard title="Certificates Issued" value={summary.certificatesIssued} variant="success" />
      </div>

      <div className="row mt-2">
        <div className="col-md-6">
          <div className="card card-stat mb-3">
            <div className="card-body">
              <h6 className="mb-3">Jobs by Wipe Standard</h6>
              <ResponsiveContainer width="100%" height={250}>
                <BarChart data={chartData}>
                  <CartesianGrid strokeDasharray="3 3" />
                  <XAxis dataKey="standard" tick={{ fontSize: 10 }} />
                  <YAxis allowDecimals={false} />
                  <Tooltip />
                  <Bar dataKey="count" fill="#1a3d5c" radius={[4, 4, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            </div>
          </div>
        </div>
        <div className="col-md-6">
          <div className="card card-stat mb-3">
            <div className="card-body">
              <h6 className="mb-3">Recent Ledger Transactions</h6>
              <table className="table table-sm">
                <thead>
                  <tr><th>Job</th><th>Device</th><th>Standard</th><th>Status</th></tr>
                </thead>
                <tbody>
                  {summary.recentTransactions?.map((j) => (
                    <tr key={j.id}>
                      <td>#{j.id}</td>
                      <td>{j.deviceSerialNumber}</td>
                      <td>{j.wipeStandard}</td>
                      <td><StatusBadge status={j.status} /></td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    </Layout>
  );
}
