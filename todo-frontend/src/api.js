import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
});

export const getAllTasks  = ()           => api.get('/getAllTasks');
export const getTask      = (id)         => api.get(`/getTask/${id}`);
export const createTask   = (data)       => api.post('/create', data);
export const updateTask   = (id, data)   => api.put(`/update/${id}`, data);
export const deleteTask   = (id)         => api.delete(`/delete/${id}`);
