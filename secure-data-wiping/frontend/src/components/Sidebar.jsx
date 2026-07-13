import React from 'react';
import { NavLink } from 'react-router-dom';
import { useAuth } from '../context/AuthContext.jsx';

const LINKS = {
  ADMIN: [
    { to: '/', label: 'Dashboard' },
    { to: '/devices', label: 'Devices' },
    { to: '/wipe-jobs', label: 'Wipe Jobs' },
    { to: '/certificates', label: 'Certificates' },
    { to: '/reports', label: 'Reports' }
  ],
  AUDITOR: [
    { to: '/', label: 'Dashboard' },
    { to: '/verification-queue', label: 'Verification Queue' },
    { to: '/certificates', label: 'Certificates' },
    { to: '/devices', label: 'Devices' }
  ],
  TECHNICIAN: [
    { to: '/', label: 'Dashboard' },
    { to: '/devices', label: 'Devices' },
    { to: '/wipe-jobs', label: 'My Wipe Jobs' }
  ]
};

export default function Sidebar() {
  const { user } = useAuth();
  const links = LINKS[user?.role] || [];

  return (
    <div className="sidebar p-2">
      <div className="text-center py-3">
        <strong>SDW Console</strong>
      </div>
      {links.map((l) => (
        <NavLink key={l.to} to={l.to} end={l.to === '/'} className={({ isActive }) => (isActive ? 'active' : '')}>
          {l.label}
        </NavLink>
      ))}
    </div>
  );
}
