import { useEffect, useState } from 'react';
import { studentApi } from './api/studentApi';

const EMPTY = { studentName: '', department: 'CSE', email: '', marks: '' };

export default function App() {
  const [students, setStudents] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState(null);
  const [search, setSearch] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const loadStudents = async () => {
    setLoading(true);
    setError('');
    try {
      const data = await studentApi.getAll();
      setStudents(data);
    } catch (err) {
      setError(`Unable to reach backend API: ${err.message}. Start Day-01/Day-02 Spring Boot app on :8080.`);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => { loadStudents(); }, []);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    const payload = { ...form, marks: Number(form.marks) };
    try {
      if (editingId) {
        await studentApi.update(editingId, payload);
      } else {
        await studentApi.create(payload);
      }
      setForm(EMPTY);
      setEditingId(null);
      await loadStudents();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleEdit = (s) => {
    setEditingId(s.studentId);
    setForm({ studentName: s.studentName, department: s.department, email: s.email, marks: String(s.marks ?? '') });
  };

  const handleDelete = async (id) => {
    try {
      await studentApi.remove(id);
      await loadStudents();
    } catch (err) {
      setError(err.message);
    }
  };

  const filtered = students.filter((s) =>
    `${s.studentName} ${s.department} ${s.email}`.toLowerCase().includes(search.toLowerCase())
  );

  return (
    <div className="container">
      <header>
        <h1>Student Management System</h1>
        <p>React JS Frontend integrated with Spring Boot REST API</p>
      </header>

      {error && <div className="alert error">{error}</div>}

      <form className="card form-grid" onSubmit={handleSubmit}>
        <input
          placeholder="Student Name"
          value={form.studentName}
          onChange={(e) => setForm({ ...form, studentName: e.target.value })}
          required
        />
        <select value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })}>
          <option>CSE</option><option>ECE</option><option>IT</option><option>MECH</option>
        </select>
        <input
          type="email"
          placeholder="Email"
          value={form.email}
          onChange={(e) => setForm({ ...form, email: e.target.value })}
          required
        />
        <input
          type="number"
          min="0"
          max="100"
          step="0.5"
          placeholder="Marks (0-100)"
          value={form.marks}
          onChange={(e) => setForm({ ...form, marks: e.target.value })}
          required
        />
        <button type="submit">{editingId ? 'Update Student' : 'Register Student'}</button>
        {editingId && (
          <button type="button" className="secondary" onClick={() => { setEditingId(null); setForm(EMPTY); }}>
            Cancel
          </button>
        )}
      </form>

      <div className="toolbar">
        <input
          type="search"
          placeholder="Search students by name, dept, or email..."
          value={search}
          onChange={(e) => setSearch(e.target.value)}
        />
        <button type="button" className="secondary" onClick={loadStudents}>Refresh</button>
      </div>

      {loading ? (
        <p className="muted">Loading students...</p>
      ) : (
        <div className="card table-wrap">
          <table>
            <thead>
              <tr><th>ID</th><th>Name</th><th>Department</th><th>Email</th><th>Marks</th><th>Actions</th></tr>
            </thead>
            <tbody>
              {filtered.map((s) => (
                <tr key={s.studentId}>
                  <td>{s.studentId}</td>
                  <td>{s.studentName}</td>
                  <td>{s.department}</td>
                  <td>{s.email}</td>
                  <td>{s.marks}</td>
                  <td>
                    <button className="secondary small" onClick={() => handleEdit(s)}>Edit</button>
                    <button className="danger small" onClick={() => handleDelete(s.studentId)}>Delete</button>
                  </td>
                </tr>
              ))}
              {filtered.length === 0 && (
                <tr><td colSpan="6" className="muted">No student records found.</td></tr>
              )}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
