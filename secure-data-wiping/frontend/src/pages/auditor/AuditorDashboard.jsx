import React, { useEffect, useState } from 'react';
import Layout from '../../components/Layout.jsx';
import Loader from '../../components/Loader.jsx';
import StatCard from '../../components/StatCard.jsx';
import { getDashboardSummary } from '../../services/dashboardService';

export default function AuditorDashboard() {
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getDashboardSummary().then((res) => setSummary(res.data)).finally(() => setLoading(false));
  }, []);

  if (loading) return <Layout><Loader text="Loading dashboard..." /></Layout>;

  return (
    <Layout>
      <h4 className="mb-4">Auditor Dashboard</h4>
      <div className="row">
        <StatCard title="Pending Verification" value={summary.pendingVerification} variant="warning" />
        <StatCard title="Approved (Verified)" value={summary.completedJobs} variant="success" />
        <StatCard title="Rejected" value={summary.rejectedJobs} variant="danger" />
      </div>
      <p className="text-muted mt-3">
        Go to <strong>Verification Queue</strong> in the sidebar to review completed wipe jobs awaiting sign-off.
      </p>
    </Layout>
  );
}
