import React from 'react';
import { useAuth } from '../context/AuthContext.jsx';
import { useNavigate } from 'react-router-dom';

export default function Navbar() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar navbar-light bg-white border-bottom px-3">
      <span className="navbar-brand mb-0 h5">Secure Data Wiping for Trustworthy IT Systems</span>
      {user && (
        <div className="d-flex align-items-center gap-3">
          <span className="text-muted small">
            {user.username} <span className="badge bg-secondary ms-1">{user.role}</span>
          </span>
          <button className="btn btn-outline-danger btn-sm" onClick={handleLogout}>Logout</button>
        </div>
      )}
    </nav>
  );
}
