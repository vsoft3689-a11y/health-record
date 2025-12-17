import React, { useState, useEffect } from 'react';
import { toast } from 'react-toastify';
import Navbar from '../components/Navbar';
import { adminAPI } from '../services/api';
import './AdminDashboard.css';

const AdminDashboard = () => {
  const [stats, setStats] = useState(null);
  const [logs, setLogs] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchData();
  }, []);

  const fetchData = async () => {
    try {
      const [statsResponse, logsResponse] = await Promise.all([
        adminAPI.getStats(),
        adminAPI.getLogs(50)
      ]);
      setStats(statsResponse.data);
      setLogs(logsResponse.data);
    } catch (error) {
      toast.error('Failed to fetch admin data');
    } finally {
      setLoading(false);
    }
  };

  const formatDate = (dateString) => {
    if (!dateString) return 'N/A';
    return new Date(dateString).toLocaleString();
  };

  if (loading) {
    return (
      <div>
        <Navbar />
        <div className="container">
          <p>Loading...</p>
        </div>
      </div>
    );
  }

  return (
    <div>
      <Navbar />
      <div className="container">
        <h1>Admin Dashboard</h1>
        
        {stats && (
          <div className="stats-grid">
            <div className="stat-card">
              <h3>Total Users</h3>
              <p className="stat-value">{stats.totalUsers}</p>
            </div>
            <div className="stat-card">
              <h3>Total Records</h3>
              <p className="stat-value">{stats.totalRecords}</p>
            </div>
            <div className="stat-card">
              <h3>Unique Files</h3>
              <p className="stat-value">{stats.uniqueFiles}</p>
            </div>
            <div className="stat-card">
              <h3>Duplicate Ratio</h3>
              <p className="stat-value">{stats.duplicateRatio}</p>
            </div>
            <div className="stat-card">
              <h3>Total Logs</h3>
              <p className="stat-value">{stats.totalLogs}</p>
            </div>
          </div>
        )}

        <div className="card">
          <h2>Recent Audit Logs</h2>
          <table className="table">
            <thead>
              <tr>
                <th>Timestamp</th>
                <th>User</th>
                <th>Action</th>
                <th>Status</th>
                <th>Details</th>
              </tr>
            </thead>
            <tbody>
              {logs.map((log) => (
                <tr key={log.id}>
                  <td>{formatDate(log.timestamp)}</td>
                  <td>{log.user?.email || 'N/A'}</td>
                  <td>{log.actionType}</td>
                  <td>
                    <span className={`status-badge status-${log.status.toLowerCase()}`}>
                      {log.status}
                    </span>
                  </td>
                  <td>{log.details || 'N/A'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
};

export default AdminDashboard;

