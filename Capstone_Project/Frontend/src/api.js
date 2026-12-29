const GW = import.meta.env.VITE_API_GATEWAY || 'http://localhost:8080/api';

async function req(path, options = {}, token = null) {
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  if (token) headers.Authorization = `Bearer ${token}`;
  const res = await fetch(`${GW}${path}`, { ...options, headers });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || `HTTP ${res.status}`);
  }
  return res.status === 204 ? null : res.json();
}

export const eventHubApi = {
  login: (username, password) => req('/auth/login', { method: 'POST', body: JSON.stringify({ username, password }) }),
  register: (payload) => req('/auth/register', { method: 'POST', body: JSON.stringify(payload) }),
  getCategories: () => req('/categories'),
  createCategory: (payload, token) => req('/categories', { method: 'POST', body: JSON.stringify(payload) }, token),
  searchEvents: (params = {}) => {
    const qs = new URLSearchParams(Object.entries(params).filter(([, v]) => v !== '' && v != null)).toString();
    return req(`/events${qs ? `?${qs}` : ''}`);
  },
  createEvent: (payload, token) => req('/events', { method: 'POST', body: JSON.stringify(payload) }, token),
  deleteEvent: (id, token) => req(`/events/${id}`, { method: 'DELETE' }, token),
  reserveSeats: (id, qty, token) => req(`/events/${id}/reserve?qty=${qty}`, { method: 'PUT' }, token),
  releaseSeats: (id, qty, token) => req(`/events/${id}/release?qty=${qty}`, { method: 'PUT' }, token),
  bookTicket: (payload, token) => req('/tickets', { method: 'POST', body: JSON.stringify(payload) }, token),
  getTickets: (username, token) => req(`/tickets${username ? `?username=${encodeURIComponent(username)}` : ''}`, {}, token),
  getTicketByCode: (code, token) => req(`/tickets/code/${encodeURIComponent(code)}`, {}, token),
  processPayment: (payload, token) => req('/payments', { method: 'POST', body: JSON.stringify(payload) }, token),
  checkIn: (payload, token) => req('/checkins', { method: 'POST', body: JSON.stringify(payload) }, token),
  getCheckIns: (token) => req('/checkins', {}, token),
  getReportSummary: (token) => req('/reports/summary', {}, token),
  getNotifications: (token) => req('/notifications', {}, token),
};
