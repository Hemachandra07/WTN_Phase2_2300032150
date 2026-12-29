import { useState } from 'react';
import { Header, Footer, StudentList, StudentDetails } from './components';

const STUDENTS = [
  { id: 1, name: 'Aarav Sharma', department: 'CSE', email: 'aarav@wipro.edu', marks: 91 },
  { id: 2, name: 'Priya Nair', department: 'ECE', email: 'priya@wipro.edu', marks: 88 },
  { id: 3, name: 'Rohan Verma', department: 'IT', email: 'rohan@wipro.edu', marks: 79 },
  { id: 4, name: 'Divya Patel', department: 'CSE', email: 'divya@wipro.edu', marks: 95 },
  { id: 5, name: 'Karthik Reddy', department: 'MECH', email: 'karthik@wipro.edu', marks: 72 },
];

export default function App() {
  const [selected, setSelected] = useState(STUDENTS[0]);
  return (
    <div>
      <Header />
      <main>
        <StudentList students={STUDENTS} onSelect={setSelected} />
        <StudentDetails student={selected} />
      </main>
      <Footer />
    </div>
  );
}
