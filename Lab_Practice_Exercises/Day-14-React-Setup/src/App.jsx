import { Welcome } from './Welcome';

export default function App() {
  const student = {
    id: 'WTN-101',
    name: 'Aarav Sharma',
    department: 'CSE',
    email: 'aarav.sharma@wipro.edu',
  };
  return <Welcome student={student} />;
}
