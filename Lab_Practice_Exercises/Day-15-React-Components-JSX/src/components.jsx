export function Header() {
  return (
    <header>
      <h1>Student Management Portal</h1>
    </header>
  );
}

export function Footer() {
  return (
    <footer>
      <p>© 2026 Wipro TalentNext Full Stack Practice</p>
    </footer>
  );
}

export function StudentCard({ student, onSelect }) {
  return (
    <div className="student-card" onClick={() => onSelect?.(student)}>
      <h3>{student.name}</h3>
      <p>ID: {student.id} | Dept: {student.department}</p>
      <p>Marks: {student.marks}</p>
    </div>
  );
}

export function StudentDetails({ student }) {
  if (!student) return <p>Select a student to inspect details.</p>;
  return (
    <div className="student-details">
      <h2>Student Details</h2>
      <p><strong>ID:</strong> {student.id}</p>
      <p><strong>Name:</strong> {student.name}</p>
      <p><strong>Department:</strong> {student.department}</p>
      <p><strong>Email:</strong> {student.email}</p>
      <p><strong>Marks:</strong> {student.marks}</p>
    </div>
  );
}

export function StudentList({ students, onSelect }) {
  return (
    <div className="student-grid">
      {students.map((s) => (
        <StudentCard key={s.id} student={s} onSelect={onSelect} />
      ))}
    </div>
  );
}
