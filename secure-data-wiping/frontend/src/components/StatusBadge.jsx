import React from 'react';

const COLORS = {
  PENDING: 'secondary',
  IN_PROGRESS: 'info',
  COMPLETED: 'primary',
  VERIFIED: 'success',
  FAILED: 'danger',
  REJECTED: 'danger',
  REGISTERED: 'secondary',
  WIPE_IN_PROGRESS: 'info',
  WIPED: 'primary'
};

export default function StatusBadge({ status }) {
  return <span className={`badge bg-${COLORS[status] || 'secondary'}`}>{status}</span>;
}
