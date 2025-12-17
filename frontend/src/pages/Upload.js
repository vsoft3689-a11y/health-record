import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { toast } from 'react-toastify';
import Navbar from '../components/Navbar';
import { healthRecordAPI } from '../services/api';
import './Upload.css';

const Upload = () => {
  const [file, setFile] = useState(null);
  const [description, setDescription] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();

  const handleFileChange = (e) => {
    const selectedFile = e.target.files[0];
    if (selectedFile) {
      if (selectedFile.size > 20 * 1024 * 1024) {
        toast.error('File size must be less than 20MB');
        return;
      }
      setFile(selectedFile);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    
    if (!file) {
      toast.error('Please select a file');
      return;
    }

    setLoading(true);
    try {
      await healthRecordAPI.upload(file, description);
      toast.success('File uploaded successfully!');
      setFile(null);
      setDescription('');
      navigate('/records');
    } catch (error) {
      toast.error(error.response?.data?.message || 'Upload failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <Navbar />
      <div className="container">
        <h1>Upload Health Record</h1>
        <div className="card">
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>Select File (PDF, JPG, PNG, DOC - Max 20MB)</label>
              <input
                type="file"
                accept=".pdf,.jpg,.jpeg,.png,.doc,.docx"
                onChange={handleFileChange}
                required
              />
              {file && (
                <p className="file-info">
                  Selected: {file.name} ({(file.size / 1024 / 1024).toFixed(2)} MB)
                </p>
              )}
            </div>
            
            <div className="form-group">
              <label>Description (Optional)</label>
              <textarea
                value={description}
                onChange={(e) => setDescription(e.target.value)}
                placeholder="Enter a description for this record"
                rows="4"
              />
            </div>
            
            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? 'Uploading...' : 'Upload File'}
            </button>
          </form>
        </div>
        
        <div className="info-card">
          <h3>Upload Information</h3>
          <ul>
            <li>Files are automatically encrypted using AES-256</li>
            <li>Duplicate files are detected using SHA-256 hashing</li>
            <li>Only metadata is stored for duplicate files</li>
            <li>All uploads are logged for audit purposes</li>
          </ul>
        </div>
      </div>
    </div>
  );
};

export default Upload;

