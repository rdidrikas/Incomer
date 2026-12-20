import { Routes, Route, Navigate, Outlet } from 'react-router-dom';
import Home from './pages/Home';
import Budgets from './pages/Budgets'; 
import Transactions from './pages/Transactions';
import AuthPage from './pages/AuthPage';
import Layout from './components/ui/Layout';
import { AuthProvider, useAuth } from './hooks/useAuth';

// Shows the page only to a logged-in user, as the backend reports it
const ProtectedRoute = () => {
  const { user } = useAuth();

  // The session check is still running, so it is too early to send anyone to the login page
  if (user === undefined) {
    return (
      <div className="flex h-screen items-center justify-center bg-slate-50 text-slate-500 font-medium">
        Loading...
      </div>
    );
  }

  return user ? <Outlet /> : <Navigate to="/login" replace />;
};

function App() {
  return (
    <AuthProvider>
      <Routes>
        {/* Public Route */}
        <Route path="/login" element={<AuthPage />} />

        {/* Grouped Protected Routes */}
        <Route element={<ProtectedRoute />}>
          <Route element={<Layout />}>
            <Route path="/" element={<Home />} />
            <Route path="/budgets" element={<Budgets />} />
            <Route path="/transactions" element={<Transactions />} />
          </Route>
        </Route>

        {/* Catch-all */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </AuthProvider>
  );
}

export default App;