import { createContext, useContext, useState } from 'react';
import { BrowserRouter, Link, Navigate, Route, Routes } from 'react-router-dom';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const login = (username, role = 'STUDENT') => setUser({ username, role });
  const logout = () => setUser(null);
  return <AuthContext.Provider value={{ user, login, logout }}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);

function ProtectedRoute({ children }) {
  const { user } = useAuth();
  return user ? children : <Navigate to="/login" replace />;
}

const Home = () => <h2>Home – Student Portal</h2>;
const Courses = () => <h2>Courses Catalog</h2>;
const About = () => <h2>About Wipro TalentNext</h2>;
const StudentDashboard = () => {
  const { user, logout } = useAuth();
  return (
    <div>
      <h2>Student Dashboard (Protected)</h2>
      <p>Signed in as <strong>{user.username}</strong> ({user.role})</p>
      <button onClick={logout}>Logout</button>
    </div>
  );
};

function Login() {
  const { login } = useAuth();
  return <button onClick={() => login('aarav.sharma', 'STUDENT')}>Login as Aarav</button>;
}

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <nav>
          <Link to="/">Home</Link> | <Link to="/students">Student</Link> |{' '}
          <Link to="/courses">Courses</Link> | <Link to="/about">About</Link>
        </nav>
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/login" element={<Login />} />
          <Route path="/students" element={<ProtectedRoute><StudentDashboard /></ProtectedRoute>} />
          <Route path="/courses" element={<Courses />} />
          <Route path="/about" element={<About />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}
