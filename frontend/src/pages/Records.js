import React, { useState, useEffect } from 'react';
import { toast } from 'react-toastify';
import { useAuth } from '../context/AuthContext';
import Navbar from '../components/Navbar';
import { healthRecordAPI } from '../services/api';
import './Records.css';

const Records = () => {
  const { user } = useAuth();
  const [records, setRecords] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchRecords();
  }, []);

  const fetchRecords = async () => {
    try {
      const token = localStorage.getItem('token');
      if (!token) {
        toast.error('Not authenticated. Please login again.');
        window.location.href = '/login';
        return;
      }
      console.log('Fetching records with token:', token.substring(0, 20) + '...');
      const response = await healthRecordAPI.getAll();
      setRecords(response.data);
    } catch (error) {
      console.error('Error fetching records:', error);
      if (error.response?.status === 403) {
        toast.error('Access denied. Please login again.');
        window.location.href = '/login';
      } else if (error.response?.status === 401) {
        toast.error('Session expired. Please login again.');
        window.location.href = '/login';
      } else {
        toast.error('Failed to fetch records: ' + (error.response?.data?.message || error.message));
      }
    } finally {
      setLoading(false);
    }
  };

  const handleDownload = async (id, fileName) => {
    try {
      const response = await healthRecordAPI.download(id);
      const url = window.URL.createObjectURL(new Blob([response.data]));
      const link = document.createElement('a');
      link.href = url;
      link.setAttribute('download', fileName);
      document.body.appendChild(link);
      link.click();
      link.remove();
      toast.success('File downloaded');
    } catch (error) {
      toast.error('Download failed');
    }
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this record?')) {
      return;
    }

    try {
      const token = localStorage.getItem('token');
      if (!token) {
        toast.error('Not authenticated. Please login again.');
        window.location.href = '/login';
        return;
      }
      
      console.log('Deleting record:', id, 'with token:', token.substring(0, 20) + '...');
      await healthRecordAPI.delete(id);
      toast.success('Record deleted successfully');
      // Refresh the records list
      await fetchRecords();
    } catch (error) {
      console.error('Delete error:', error);
      console.error('Error response:', error.response);
      
      if (error.response?.status === 403) {
        // Check if it's an authentication issue or permission issue
        const errorMessage = error.response?.data?.message || error.response?.data || 'Access denied';
        const errorString = typeof errorMessage === 'string' ? errorMessage : JSON.stringify(errorMessage);
        
        // Check backend logs to see if token validation failed
        console.error('403 Error Details:', {
          message: errorString,
          status: error.response.status,
          headers: error.response.headers
        });
        
        // Check if it's clearly a token/authentication issue
        const isTokenIssue = errorString.toLowerCase().includes('expired') || 
            errorString.toLowerCase().includes('invalid token') ||
            errorString.toLowerCase().includes('authentication') ||
            errorString.toLowerCase().includes('user not found');
        
        if (isTokenIssue) {
          toast.error('Session expired. Please refresh the page and login again.', {
            autoClose: 4000
          });
          // Give user time to read the message before redirecting
          setTimeout(() => {
            localStorage.clear();
            window.location.href = '/login';
          }, 4000);
        } else {
          // Likely a permission or record ownership issue
          toast.error('Delete failed: ' + errorString + '. Please check if you own this record.', {
            autoClose: 5000
          });
        }
      } else if (error.response?.status === 401) {
        toast.error('Session expired. Redirecting to login...', {
          autoClose: 2000
        });
        setTimeout(() => {
          localStorage.clear();
          window.location.href = '/login';
        }, 2000);
      } else if (error.response?.status === 404) {
        toast.error('Record not found. It may have already been deleted.');
        // Refresh the list to update
        fetchRecords();
      } else {
        toast.error('Delete failed: ' + (error.response?.data?.message || error.response?.data || error.message));
      }
    }
  };

  const formatDate = (dateString) => {
    if (!dateString) return 'N/A';
    return new Date(dateString).toLocaleString();
  };

  const formatFileSize = (bytes) => {
    if (!bytes) return 'N/A';
    if (bytes < 1024) return bytes + ' B';
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB';
    return (bytes / (1024 * 1024)).toFixed(2) + ' MB';
  };

  if (loading) {
    return (
      <div>
        <Navbar />
        <div className="container">
          <p>Loading records...</p>
        </div>
      </div>
    );
  }

  return (
    <div>
      <Navbar />
      <div className="container">
        <h1>{user?.role === 'DOCTOR' ? 'Accessible Health Records' : 'My Health Records'}</h1>
        
        {records.length === 0 ? (
          <div className="card">
            {user?.role === 'DOCTOR' ? (
              <p>No records available. You need permission from patients to view their records.</p>
            ) : (
              <p>No records found. <a href="/upload">Upload your first record</a></p>
            )}
          </div>
        ) : (
          <div className="card">
            <table className="table">
              <thead>
                <tr>
                  <th>File Name</th>
                  <th>Type</th>
                  <th>Size</th>
                  <th>Upload Date</th>
                  <th>Last Accessed</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {records.map((record) => (
                  <tr key={record.id}>
                    <td>{record.fileName}</td>
                    <td>{record.fileType}</td>
                    <td>{formatFileSize(record.originalSize)}</td>
                    <td>{formatDate(record.uploadDate)}</td>
                    <td>{formatDate(record.lastAccessed)}</td>
                    <td>
                      <button
                        onClick={() => handleDownload(record.id, record.fileName)}
                        className="btn btn-primary"
                        style={{ marginRight: '8px' }}
                      >
                        Download
                      </button>
                      <button
                        onClick={() => handleDelete(record.id)}
                        className="btn btn-danger"
                      >
                        Delete
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default Records;

