import { apiClient } from './client';

export async function login(credentials) {
  const { data } = await apiClient.post('/api/auth/login', credentials);
  return data;
}

export async function createProduct(payload) {
  const { data } = await apiClient.post('/api/products', payload);
  return data;
}

export async function updateProduct(id, payload) {
  const { data } = await apiClient.put(`/api/products/${id}`, payload);
  return data;
}

export async function deleteProduct(id) {
  await apiClient.delete(`/api/products/${id}`);
}

export async function listProducts() {
  const { data } = await apiClient.get('/api/products');
  return data;
}

export async function createCustomer(payload) {
  const { data } = await apiClient.post('/api/customers', payload);
  return data;
}

export async function updateCustomer(id, payload) {
  const { data } = await apiClient.put(`/api/customers/${id}`, payload);
  return data;
}

export async function deleteCustomer(id) {
  await apiClient.delete(`/api/customers/${id}`);
}

export async function listCustomers() {
  const { data } = await apiClient.get('/api/customers');
  return data;
}

export async function createCashier(payload) {
  const { data } = await apiClient.post('/api/cashiers', payload);
  return data;
}

export async function updateCashier(id, payload) {
  const { data } = await apiClient.put(`/api/cashiers/${id}`, payload);
  return data;
}

export async function deleteCashier(id) {
  await apiClient.delete(`/api/cashiers/${id}`);
}

export async function listCashiers() {
  const { data } = await apiClient.get('/api/cashiers');
  return data;
}

export async function startSimulation() {
  const { data } = await apiClient.post('/api/simulation/start');
  return data;
}

export async function stopSimulation() {
  const { data } = await apiClient.post('/api/simulation/stop');
  return data;
}

export async function getSimulationStatus() {
  const { data } = await apiClient.get('/api/simulation/status');
  return data;
}

export async function assignClienteToCashier(payload) {
  const { data } = await apiClient.post('/api/simulation/assign', payload);
  return data;
}

export async function finalizeManualSale(payload) {
  const { data } = await apiClient.post('/api/simulation/finalize-sale', payload);
  return data;
}

export async function getSimulationReport() {
  const { data } = await apiClient.get('/api/simulation/report');
  return data;
}
