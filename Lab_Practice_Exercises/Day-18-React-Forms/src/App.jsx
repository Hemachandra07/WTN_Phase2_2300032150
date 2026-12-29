import { useRef, useState } from 'react';

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const ROLL_RE = /^[A-Z]{2,4}-\d{3,5}$/;

export function ControlledRegistrationForm() {
  const [form, setForm] = useState({ name: '', rollNumber: '', email: '', department: 'CSE', gender: '' });
  const [errors, setErrors] = useState({});
  const [submitted, setSubmitted] = useState(null);

  const validate = () => {
    const e = {};
    if (!form.name.trim()) e.name = 'Student name is required';
    if (!ROLL_RE.test(form.rollNumber)) e.rollNumber = 'Roll number must match format e.g. CSE-1001';
    if (!EMAIL_RE.test(form.email)) e.email = 'Enter a valid email address';
    if (!form.gender) e.gender = 'Please select gender';
    return e;
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    const errs = validate();
    setErrors(errs);
    if (Object.keys(errs).length === 0) setSubmitted(form);
  };

  return (
    <form onSubmit={handleSubmit} noValidate>
      <h3>Controlled Registration Form</h3>
      <input placeholder="Student Name" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} />
      {errors.name && <span>{errors.name}</span>}
      <input placeholder="Roll Number (CSE-1001)" value={form.rollNumber} onChange={(e) => setForm({ ...form, rollNumber: e.target.value.toUpperCase() })} />
      {errors.rollNumber && <span>{errors.rollNumber}</span>}
      <input placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} />
      {errors.email && <span>{errors.email}</span>}
      <select value={form.department} onChange={(e) => setForm({ ...form, department: e.target.value })}>
        <option>CSE</option><option>ECE</option><option>IT</option><option>MECH</option>
      </select>
      <select value={form.gender} onChange={(e) => setForm({ ...form, gender: e.target.value })}>
        <option value="">Select Gender</option><option>Female</option><option>Male</option><option>Other</option>
      </select>
      {errors.gender && <span>{errors.gender}</span>}
      <button type="submit">Register</button>
      {submitted && <pre>{JSON.stringify(submitted, null, 2)}</pre>}
    </form>
  );
}

export function UncontrolledRegistrationForm() {
  const nameRef = useRef(null);
  const emailRef = useRef(null);
  const [output, setOutput] = useState('');

  const handleSubmit = (e) => {
    e.preventDefault();
    setOutput(`${nameRef.current.value} <${emailRef.current.value}>`);
  };

  return (
    <form onSubmit={handleSubmit}>
      <h3>Uncontrolled Registration Form</h3>
      <input ref={nameRef} placeholder="Student Name" required />
      <input ref={emailRef} type="email" placeholder="Email" required />
      <button type="submit">Submit</button>
      {output && <p>Submitted: {output}</p>}
    </form>
  );
}
