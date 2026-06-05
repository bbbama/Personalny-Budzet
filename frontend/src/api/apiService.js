const BASE_URL = '/api';

async function handleResponse(response) {
  if (!response.ok) {
    let message = 'Wystąpił błąd serwera';
    try {
      const errorData = await response.json();
      message = errorData.message || errorData.error || message;
    } catch (e) {}
    throw new Error(message);
  }
  if (response.status === 204) return null;
  return response.json();
}

export const apiService = {
  async getAccounts() {
    const response = await fetch(`${BASE_URL}/accounts`);
    return handleResponse(response);
  },

  async getAccount(id) {
    const response = await fetch(`${BASE_URL}/accounts/${id}`);
    return handleResponse(response);
  },

  async createAccount(data) {
    const response = await fetch(`${BASE_URL}/accounts`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    });
    return handleResponse(response);
  },

  async deleteAccount(id) {
    const response = await fetch(`${BASE_URL}/accounts/${id}`, {
      method: 'DELETE',
    });
    return handleResponse(response);
  },

  async getTransactions(from, to, type) {
    const params = new URLSearchParams();
    if (from) params.append('from', from);
    if (to) params.append('to', to);
    if (type) params.append('type', type);
    const query = params.toString();
    const url = `${BASE_URL}/transactions${query ? '?' + query : ''}`;
    const response = await fetch(url);
    return handleResponse(response);
  },

  async createTransaction(data) {
    const response = await fetch(`${BASE_URL}/transactions`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(data),
    });
    return handleResponse(response);
  },

  async deleteTransaction(id) {
    const response = await fetch(`${BASE_URL}/transactions/${id}`, {
      method: 'DELETE',
    });
    return handleResponse(response);
  },

  async getSummary() {
    const response = await fetch(`${BASE_URL}/summary`);
    return handleResponse(response);
  },
};
