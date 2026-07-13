import React from 'react';
import Navbar from './Navbar.jsx';
import Sidebar from './Sidebar.jsx';

export default function Layout({ children }) {
  return (
    <div className="d-flex">
      <div style={{ width: 220 }}>
        <Sidebar />
      </div>
      <div className="flex-grow-1">
        <Navbar />
        <div className="p-4">{children}</div>
      </div>
    </div>
  );
}
