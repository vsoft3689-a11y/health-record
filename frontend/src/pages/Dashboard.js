import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import Navbar from '../components/Navbar';
import './Dashboard.css';

const Dashboard = () => {
  const { user } = useAuth();
  const role = user?.role || 'PATIENT';
  const isDoctor = role === 'DOCTOR';

  return (
    <div>
      <Navbar />
      <div className="container">
        <div className="dashboard-header">
          <h1>{isDoctor ? 'Doctor Dashboard' : 'Patient Dashboard'}</h1>
          <p>
            {isDoctor
              ? 'Access and review patient records you have permission to view.'
              : 'Securely upload and manage your health records.'}
          </p>
        </div>
        
        <div className="dashboard-grid">
          {!isDoctor && (
            <Link to="/upload" className="dashboard-card">
              <div className="card-icon">📤</div>
              <h2>Upload Record</h2>
              <p>Upload your health records securely</p>
            </Link>
          )}
          
          <Link to="/records" className="dashboard-card">
            <div className="card-icon">{isDoctor ? '🩺' : '📋'}</div>
            <h2>{isDoctor ? 'Accessible Records' : 'My Records'}</h2>
            <p>
              {isDoctor
                ? 'View patient records you have access to.'
                : 'View and manage your health records.'}
            </p>
          </Link>
        </div>

        <div className="info-card">
          <h3>{isDoctor ? 'Doctor Tools' : 'Features'}</h3>
          <ul>
            {isDoctor ? (
              <>
                <li>View patient records with granted permissions</li>
                <li>Audit logging for every access</li>
                <li>Secure downloads of authorized records</li>
              </>
            ) : (
              <>
                <li>Secure file upload with encryption</li>
                <li>Automatic duplicate detection</li>
                <li>Role-based access control</li>
                <li>Complete audit logging</li>
              </>
            )}
          </ul>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;

