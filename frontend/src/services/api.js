import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
});

// Add token to requests
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
      console.log('Adding token to request:', config.url);
    } else {
      console.warn('No token found for request:', config.url);
    }
    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

// Handle 401 and 403 errors
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      console.error('Unauthorized - session expired');
      // Don't redirect immediately, let the component handle it
      // This allows for better error messages
    } else if (error.response?.status === 403) {
      console.error('Forbidden - access denied:', error.response?.data);
      // Don't redirect immediately, let the component handle it
      // Check if it's an auth issue or permission issue
      const errorMessage = error.response?.data?.message || error.response?.data || '';
      if (errorMessage.includes('expired') || errorMessage.includes('invalid') || errorMessage.includes('token')) {
        // Token issue - will be handled by component
        console.error('Token validation failed');
      } else {
        // Permission issue - don't redirect, just show error
        console.error('Access denied - permission issue');
      }
    }
    return Promise.reject(error);
  }
);

export const healthRecordAPI = {
  upload: (file, description) => {
    const formData = new FormData();
    formData.append('file', file);
    if (description) {
      formData.append('description', description);
    }
    return api.post('/records/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    });
  },

  getAll: () => api.get('/records'),
  
  getById: (id) => api.get(`/records/${id}`),
  
  download: (id) => api.get(`/records/${id}/download`, {
    responseType: 'blob'
  }),
  
  delete: (id) => api.delete(`/records/${id}`)
};

export const adminAPI = {
  getStats: () => api.get('/admin/stats'),
  getUsers: () => api.get('/admin/users'),
  getLogs: (limit = 100) => api.get(`/admin/logs?limit=${limit}`),
  getUserLogs: (userId) => api.get(`/admin/logs/${userId}`)
};

export default api;

