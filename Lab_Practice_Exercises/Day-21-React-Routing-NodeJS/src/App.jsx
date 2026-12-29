import { BrowserRouter, Link, Outlet, Route, Routes, useParams } from 'react-router-dom';

const STUDENTS = [
  { id: '1', name: 'Aarav Sharma', dept: 'CSE', marks: 91 },
  { id: '2', name: 'Priya Nair', dept: 'ECE', marks: 88 },
];

function StudentsLayout() {
  return (
    <div>
      <h2>Students (Nested Routing)</h2>
      <nav>
        {STUDENTS.map((s) => (
          <Link key={s.id} to={`/students/${s.id}`} style={{ marginRight: 12 }}>
            {s.name}
          </Link>
        ))}
      </nav>
      <Outlet />
    </div>
  );
}

function StudentProfile() {
  const { id } = useParams();
  const student = STUDENTS.find((s) => s.id === id);
  if (!student) return <p>Student #{id} not found.</p>;
  return <p><strong>{student.name}</strong> — {student.dept} — Marks: {student.marks}</p>;
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/students" element={<StudentsLayout />}>
          <Route index element={<p>Pick a student above.</p>} />
          <Route path=":id" element={<StudentProfile />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}
