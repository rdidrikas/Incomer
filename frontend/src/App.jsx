import { BrowserRouter as Router, Routes, Route } from 'react-router-dom';
import Home from './pages/Home';
import Budgets from './pages/Budgets'; 
import Transactions from './pages/Transactions';
import AuthPage from './pages/AuthPage';

function App() {
  return (
    <Router>
      <div className="app">
        <main>
          <Routes>
            <Route path="/login" element={<AuthPage />} />
            <Route path="/" element={<Home />} />
            <Route path="/budgets" element={<Budgets />} />
            <Route path="/transactions" element={<Transactions />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;