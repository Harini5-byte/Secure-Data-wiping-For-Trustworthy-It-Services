import React, { useEffect, useState } from 'react';
import Layout from '../../components/Layout.jsx';
import Loader from '../../components/Loader.jsx';
import { getCertificates, downloadCertificatePdf } from '../../services/certificateService';

export default function CertificateList() {
  const [certs, setCerts] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    getCertificates().then((res) => setCerts(res.data)).finally(() => setLoading(false));
  }, []);

  const handleDownload = async (id, number) => {
    const res = await downloadCertificatePdf(id);
    const url = window.URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }));
    const link = document.createElement('a');
    link.href = url;
    link.setAttribute('download', `${number}.pdf`);
    document.body.appendChild(link);
    link.click();
    link.remove();
  };

  return (
    <Layout>
      <h4 className="mb-4">Erasure Certificates</h4>
      {loading ? <Loader /> : (
        <div className="table-responsive">
          <table className="table bg-white align-middle">
            <thead>
              <tr>
                <th>Certificate #</th><th>Device</th><th>Standard</th>
                <th>Verified By</th><th>Ledger Hash</th><th>Issue Date</th><th></th>
              </tr>
            </thead>
            <tbody>
              {certs.map((c) => (
                <tr key={c.id}>
                  <td>{c.certificateNumber}</td>
                  <td>{c.deviceSerialNumber}</td>
                  <td>{c.wipeStandard}</td>
                  <td>{c.verifierUsername}</td>
                  <td className="hash-text" style={{ maxWidth: 160 }}>{c.hashValue}</td>
                  <td>{new Date(c.issueDate).toLocaleString()}</td>
                  <td>
                    <button className="btn btn-sm btn-outline-primary" onClick={() => handleDownload(c.id, c.certificateNumber)}>
                      Download PDF
                    </button>
                  </td>
                </tr>
              ))}
              {certs.length === 0 && (
                <tr><td colSpan={7} className="text-center text-muted">No certificates issued yet.</td></tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </Layout>
  );
}
