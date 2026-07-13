import React from 'react';

export default function StatCard({ title, value, variant = 'primary' }) {
  return (
    <div className="col-md-3 col-sm-6 mb-3">
      <div className={`card card-stat border-start border-4 border-${variant}`}>
        <div className="card-body">
          <div className="text-muted small">{title}</div>
          <div className="fs-3 fw-bold">{value ?? '-'}</div>
        </div>
      </div>
    </div>
  );
}
