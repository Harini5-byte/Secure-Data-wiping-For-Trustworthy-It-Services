import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './context/AuthContext.jsx';
import ProtectedRoute from './routes/ProtectedRoute.jsx';

import Login from './pages/auth/Login.jsx';
import Register from './pages/auth/Register.jsx';

import AdminDashboard from './pages/admin/AdminDashboard.jsx';
import AuditorDashboard from './pages/auditor/AuditorDashboard.jsx';
import VerificationQueue from './pages/auditor/VerificationQueue.jsx';
import TechnicianDashboard from './pages/technician/TechnicianDashboard.jsx';

import DeviceList from './pages/devices/DeviceList.jsx';
import DeviceForm from './pages/devices/DeviceForm.jsx';

import WipeJobList from './pages/wipejobs/WipeJobList.jsx';
import WipeJobForm from './pages/wipejobs/WipeJobForm.jsx';

import CertificateList from './pages/certificates/CertificateList.jsx';
import Reports from './pages/Reports.jsx';

function RoleDashboard() {
  const { user } = useAuth();
  if (user.role === 'ADMIN') return <AdminDashboard />;
  if (user.role === 'AUDITOR') return <AuditorDashboard />;
  return <TechnicianDashboard />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route path="/register" element={<Register />} />

      <Route path="/" element={<ProtectedRoute><RoleDashboard /></ProtectedRoute>} />

      <Route path="/devices" element={<ProtectedRoute><DeviceList /></ProtectedRoute>} />
      <Route path="/devices/new" element={
        <ProtectedRoute allowedRoles={['ADMIN', 'TECHNICIAN']}><DeviceForm /></ProtectedRoute>
      } />
      <Route path="/devices/:id/edit" element={
        <ProtectedRoute allowedRoles={['ADMIN', 'TECHNICIAN']}><DeviceForm /></ProtectedRoute>
      } />

      <Route path="/wipe-jobs" element={
        <ProtectedRoute allowedRoles={['ADMIN', 'TECHNICIAN']}><WipeJobList /></ProtectedRoute>
      } />
      <Route path="/wipe-jobs/new" element={
        <ProtectedRoute allowedRoles={['ADMIN', 'TECHNICIAN']}><WipeJobForm /></ProtectedRoute>
      } />

      <Route path="/verification-queue" element={
        <ProtectedRoute allowedRoles={['AUDITOR']}><VerificationQueue /></ProtectedRoute>
      } />

      <Route path="/certificates" element={<ProtectedRoute><CertificateList /></ProtectedRoute>} />

      <Route path="/reports" element={
        <ProtectedRoute allowedRoles={['ADMIN']}><Reports /></ProtectedRoute>
      } />

      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
