import { useState } from 'react';

export function StudentCard({ studentId, studentName, department, marks }) {
  return (
    <div className="card">
      <h4>{studentName} (#{studentId})</h4>
      <p>Department: {department}</p>
      <p>Marks: {marks}</p>
    </div>
  );
}

export function Counter() {
  const [count, setCount] = useState(0);
  return (
    <section>
      <h3>Counter: {count}</h3>
      <button onClick={() => setCount((c) => c + 1)}>+</button>
      <button onClick={() => setCount((c) => c - 1)}>-</button>
      <button onClick={() => setCount(0)}>Reset</button>
    </section>
  );
}

export function MarksCalculator() {
  const [scores, setScores] = useState({ java: 80, react: 85, sql: 75 });
  const total = Number(scores.java) + Number(scores.react) + Number(scores.sql);
  const average = (total / 3).toFixed(2);
  const status = average >= 40 && Object.values(scores).every((v) => Number(v) >= 35) ? 'PASS' : 'FAIL';

  return (
    <section>
      <h3>Marks Calculator</h3>
      {Object.keys(scores).map((sub) => (
        <label key={sub}>
          {sub.toUpperCase()}:
          <input
            type="number"
            min="0"
            max="100"
            value={scores[sub]}
            onChange={(e) => setScores({ ...scores, [sub]: e.target.value })}
          />
        </label>
      ))}
      <p>Total: {total} | Average: {average} | Result: <strong>{status}</strong></p>
    </section>
  );
}

export function StudentSearch({ students }) {
  const [query, setQuery] = useState('');
  const filtered = students.filter((s) =>
    `${s.studentName} ${s.department}`.toLowerCase().includes(query.toLowerCase())
  );

  return (
    <section>
      <h3>Student Search</h3>
      <input
        type="search"
        placeholder="Search by name or department..."
        value={query}
        onChange={(e) => setQuery(e.target.value)}
      />
      {filtered.map((s) => (
        <StudentCard key={s.studentId} {...s} />
      ))}
    </section>
  );
}
