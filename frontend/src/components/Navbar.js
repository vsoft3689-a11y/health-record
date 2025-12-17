import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Navbar.css';

const Navbar = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <nav className="navbar">
      <div className="navbar-container">
        <Link to="/dashboard" className="navbar-brand">
          Health Records
        </Link>
        <div className="navbar-menu">
          <Link to="/dashboard" className="navbar-link">Dashboard</Link>
          {user?.role !== 'DOCTOR' && (
            <Link to="/upload" className="navbar-link">Upload</Link>
          )}
          <Link to="/records" className="navbar-link">
            {user?.role === 'DOCTOR' ? 'Accessible Records' : 'My Records'}
          </Link>
          {user && user.role === 'ADMIN' && (
            <Link to="/admin" className="navbar-link">Admin</Link>
          )}
          <span className="navbar-user">
            {user?.email} {user?.role ? `(${user.role})` : ''}
          </span>
          <button onClick={handleLogout} className="btn btn-secondary">
            Logout
          </button>
        </div>
      </div>
    </nav>
  );
};

export default Navbar;

