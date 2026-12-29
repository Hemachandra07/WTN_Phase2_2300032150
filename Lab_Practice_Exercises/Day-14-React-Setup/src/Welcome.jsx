export function Welcome({ student }) {
  return (
    <section className="welcome-card">
      <h1>Welcome, {student.name}!</h1>
      <p>Student ID: {student.id}</p>
      <p>Department: {student.department}</p>
      <p>Email: {student.email}</p>
    </section>
  );
}
