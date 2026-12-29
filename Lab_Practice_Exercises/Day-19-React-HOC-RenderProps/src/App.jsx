import { useState } from 'react';
import { withLogger } from './withLogger';

function StudentListBase({ students }) {
  return (
    <ul>
      {students.map((s) => (
        <li key={s.id}>{s.name} ({s.department})</li>
      ))}
    </ul>
  );
}

function CourseListBase({ courses }) {
  return (
    <ul>
      {courses.map((c) => (
        <li key={c.code}>{c.code} - {c.title}</li>
      ))}
    </ul>
  );
}

export const StudentList = withLogger(StudentListBase);
export const CourseList = withLogger(CourseListBase);

// Render Props example
export function DataProvider({ items, render }) {
  const [filter, setFilter] = useState('');
  const visible = items.filter((i) => JSON.stringify(i).toLowerCase().includes(filter.toLowerCase()));
  return (
    <div>
      <input placeholder="Filter items..." value={filter} onChange={(e) => setFilter(e.target.value)} />
      {render(visible)}
    </div>
  );
}
