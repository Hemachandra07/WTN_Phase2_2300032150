const BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/students';

async function request(url, options = {}) {
  const res = await fetch(url, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options,
  });
  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || `HTTP ${res.status}`);
  }
  return res.status === 204 ? null : res.json();
}

export const studentApi = {
  getAll: () => request(BASE_URL),
  create: (student) => request(BASE_URL, { method: 'POST', body: JSON.stringify(student) }),
  update: (id, student) => request(`${BASE_URL}/${id}`, { method: 'PUT', body: JSON.stringify(student) }),
  remove: (id) => request(`${BASE_URL}/${id}`, { method: 'DELETE' }),
};
