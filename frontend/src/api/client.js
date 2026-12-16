import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json'
  }
});

apiClient.interceptors.request.use((config) => {
  const token = localStorage.getItem('skillbridge_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      const requestUrl = error.config?.url || '';
      if (!requestUrl.includes('/auth/login') && !requestUrl.includes('/auth/register')) {
        localStorage.removeItem('skillbridge_token');
        localStorage.removeItem('skillbridge_user');
        window.dispatchEvent(new Event('skillbridge:unauthorized'));
      }
    }
    return Promise.reject(error);
  }
);

export const extractErrorMessage = (error, fallback = 'Something went wrong. Please try again.') => {
  const data = error?.response?.data;
  if (data?.fieldErrors) {
    const firstMsg = Object.values(data.fieldErrors)[0];
    if (firstMsg) return firstMsg;
  }
  return data?.message || fallback;
};

export const authApi = {
  register: (payload) => apiClient.post('/auth/register', payload).then((r) => r.data),
  login: (payload) => apiClient.post('/auth/login', payload).then((r) => r.data),
  logout: () => apiClient.post('/auth/logout').then((r) => r.data),
  me: () => apiClient.get('/auth/me').then((r) => r.data)
};

export const rolesApi = {
  getAllRoles: () => apiClient.get('/roles').then((r) => r.data),
  getRoleById: (id) => apiClient.get(`/roles/${id}`).then((r) => r.data),
  getAllSkills: () => apiClient.get('/skills').then((r) => r.data)
};

export const profileApi = {
  getProfile: () => apiClient.get('/profile').then((r) => r.data),
  updateProfile: (payload) => apiClient.put('/profile', payload).then((r) => r.data)
};

export const studentSkillsApi = {
  getAll: () => apiClient.get('/student-skills').then((r) => r.data),
  add: (payload) => apiClient.post('/student-skills', payload).then((r) => r.data),
  update: (id, payload) => apiClient.put(`/student-skills/${id}`, payload).then((r) => r.data),
  remove: (id) => apiClient.delete(`/student-skills/${id}`)
};

export const gapApi = {
  analyze: (roleId) =>
    apiClient.get('/gap-analysis', { params: roleId ? { roleId } : {} }).then((r) => r.data),
  overview: () => apiClient.get('/gap-analysis/overview').then((r) => r.data)
};

export const roadmapApi = {
  getRoadmap: (roleId) =>
    apiClient.get('/roadmap', { params: roleId ? { roleId } : {} }).then((r) => r.data),
  updateStepStatus: (stepId, payload) =>
    apiClient.patch(`/roadmap/steps/${stepId}/status`, payload).then((r) => r.data)
};

export default apiClient;
