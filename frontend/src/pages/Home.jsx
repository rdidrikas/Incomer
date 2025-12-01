import React, { useState, useMemo } from 'react';
import { 
  LayoutDashboard, 
  Wallet, 
  ArrowRightLeft, 
  Settings, 
  LogOut, 
  ChevronLeft, 
  ChevronRight, 
  Plus, 
  TrendingUp, 
  TrendingDown,
  X,
  Menu
} from 'lucide-react';

// --- Sub-Components (Modules) ---

const Sidebar = ({ isOpen, activeTab, onTabChange }) => {
  const menuItems = ['Dashboard', 'Transactions', 'Reports', 'Settings'];
  const icons = [LayoutDashboard, ArrowRightLeft, Wallet, Settings];

  return (
    <aside className={`${isOpen ? 'w-64' : 'w-0'} transition-all duration-300 bg-slate-900 text-white hidden md:flex flex-col`}>
      <div className="p-6 flex items-center gap-3">
        <div className="w-8 h-8 bg-blue-500 rounded-lg flex items-center justify-center font-bold">ET</div>
        <span className="text-xl font-bold tracking-tight">ExpenseTracker</span>
      </div>

      <nav className="flex-1 px-4 py-4 space-y-2">
        {menuItems.map((item, idx) => {
          const Icon = icons[idx];
          return (
            <button 
              key={item}
              onClick={() => onTabChange(item)}
              className={`w-full flex items-center gap-3 px-4 py-3 rounded-lg text-sm font-medium transition-colors ${activeTab === item ? 'bg-blue-600 text-white' : 'text-slate-400 hover:bg-slate-800 hover:text-white'}`}
            >
              <Icon size={18} />
              {item}
            </button>
          );
        })}
      </nav>

      <div className="p-4 border-t border-slate-800">
        <button className="flex items-center gap-3 px-4 py-2 text-slate-400 hover:text-white text-sm font-medium w-full">
          <LogOut size={18} />
          <span>Sign Out</span>
        </button>
      </div>
    </aside>
  );
};

const Header = ({ onMenuClick, userInitials = "JD" }) => (
  <header className="h-16 bg-white border-b border-slate-200 flex items-center justify-between px-6 shrink-0">
    <button onClick={onMenuClick} className="md:hidden p-2 text-slate-600">
      <Menu size={24} />
    </button>
    <h2 className="text-lg font-semibold text-slate-700 hidden md:block">Dashboard</h2>
    <div className="flex items-center gap-4">
       <div className="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center text-blue-700 font-bold text-sm">
         {userInitials}
       </div>
    </div>
  </header>
);

const DateNavigator = ({ date, onMonthChange, onAddClick }) => (
  <div className="flex flex-col md:flex-row md:items-center justify-between mb-8 gap-4">
    <div className="flex items-center bg-white rounded-lg shadow-sm border border-slate-200 p-1 self-start">
      <button onClick={() => onMonthChange(-1)} className="p-2 hover:bg-slate-50 rounded-md text-slate-500">
        <ChevronLeft size={20} />
      </button>
      <span className="w-40 text-center font-semibold text-slate-700">
        {date.toLocaleDateString('en-US', { month: 'long', year: 'numeric' })}
      </span>
      <button onClick={() => onMonthChange(1)} className="p-2 hover:bg-slate-50 rounded-md text-slate-500">
        <ChevronRight size={20} />
      </button>
    </div>

    <button 
      onClick={onAddClick}
      className="bg-blue-600 hover:bg-blue-700 text-white px-6 py-2.5 rounded-lg font-medium flex items-center gap-2 shadow-sm transition-transform active:scale-95"
    >
      <Plus size={18} />
      Add Transaction
    </button>
  </div>
);

const StatCard = ({ title, amount, type, icon: Icon }) => (
  <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-100 flex items-center justify-between">
    <div>
      <p className="text-slate-500 text-sm font-medium mb-1">{title}</p>
      <h3 className={`text-2xl font-bold ${type === 'income' ? 'text-emerald-600' : 'text-rose-600'}`}>
        ${amount.toLocaleString()}
      </h3>
    </div>
    <div className={`p-3 rounded-full ${type === 'income' ? 'bg-emerald-100 text-emerald-600' : 'bg-rose-100 text-rose-600'}`}>
      <Icon size={24} />
    </div>
  </div>
);

const PieChartOverview = ({ total, totalIncome, totalExpense, incomePercentage, expensePercentage, balance }) => {
  if (total === 0) {
    return (
      <div className="lg:col-span-2 bg-white p-6 rounded-xl shadow-sm border border-slate-200 flex flex-col items-center justify-center min-h-[400px]">
        <h3 className="text-lg font-semibold text-slate-700 mb-8 self-start w-full">Financial Overview</h3>
        <div className="text-center text-slate-400 py-12">
          <div className="w-48 h-48 rounded-full border-4 border-slate-100 mx-auto mb-4 flex items-center justify-center bg-slate-50">
            No Data
          </div>
          <p>No transactions for this month</p>
        </div>
      </div>
    );
  }

  return (
    <div className="lg:col-span-2 bg-white p-6 rounded-xl shadow-sm border border-slate-200 flex flex-col items-center justify-center min-h-[400px]">
      <h3 className="text-lg font-semibold text-slate-700 mb-8 self-start w-full">Financial Overview</h3>
      
      <div className="relative w-64 h-64 md:w-80 md:h-80">
        {/* CSS Conic Gradient Pie Chart */}
        <div 
          className="w-full h-full rounded-full transition-all duration-500 ease-out"
          style={{
            background: `conic-gradient(
              #10b981 0deg ${incomePercentage * 3.6}deg, 
              #f43f5e ${incomePercentage * 3.6}deg 360deg
            )`
          }}
        ></div>
        {/* Inner Circle (Donut) */}
        <div className="absolute inset-0 m-auto w-4/5 h-4/5 bg-white rounded-full flex flex-col items-center justify-center shadow-inner">
          <span className="text-slate-400 text-sm font-medium">Balance</span>
          <span className="text-2xl font-bold text-slate-800">
            ${balance.toLocaleString()}
          </span>
        </div>
      </div>

      {/* Legend */}
      <div className="flex gap-8 mt-8">
        <div className="flex items-center gap-2">
          <div className="w-3 h-3 rounded-full bg-emerald-500"></div>
          <span className="text-slate-600 font-medium">Income ({Math.round(incomePercentage)}%)</span>
        </div>
        <div className="flex items-center gap-2">
          <div className="w-3 h-3 rounded-full bg-rose-500"></div>
          <span className="text-slate-600 font-medium">Expenses ({Math.round(expensePercentage)}%)</span>
        </div>
      </div>
    </div>
  );
};

const TransactionList = ({ transactions }) => (
  <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-200 flex flex-col h-full">
    <h3 className="text-lg font-semibold text-slate-700 mb-4">Recent Activity</h3>
    <div className="flex-1 overflow-y-auto pr-2 space-y-4">
      {transactions.length === 0 ? (
        <p className="text-sm text-slate-400 italic">No transactions found.</p>
      ) : (
        transactions.sort((a,b) => b.date - a.date).map(t => (
          <div key={t.id} className="flex items-center justify-between p-3 hover:bg-slate-50 rounded-lg transition-colors border border-transparent hover:border-slate-100">
            <div className="flex items-center gap-3">
              <div className={`w-10 h-10 rounded-full flex items-center justify-center ${t.type === 'income' ? 'bg-emerald-100 text-emerald-600' : 'bg-rose-100 text-rose-600'}`}>
                {t.type === 'income' ? <TrendingUp size={16} /> : <TrendingDown size={16} />}
              </div>
              <div>
                <p className="font-medium text-slate-800">{t.category}</p>
                <p className="text-xs text-slate-500">{t.date.toLocaleDateString()}</p>
              </div>
            </div>
            <span className={`font-semibold ${t.type === 'income' ? 'text-emerald-600' : 'text-rose-600'}`}>
              {t.type === 'income' ? '+' : '-'}${t.amount}
            </span>
          </div>
        ))
      )}
    </div>
  </div>
);

const TransactionModal = ({ isOpen, onClose, onSubmit }) => {
  const [formData, setFormData] = useState({
    type: 'expense',
    amount: '',
    category: '',
    description: ''
  });

  if (!isOpen) return null;

  const handleSubmit = (e) => {
    e.preventDefault();
    onSubmit(formData);
    setFormData({ type: 'expense', amount: '', category: '', description: '' });
  };

  return (
    <div className="fixed inset-0 bg-black/50 backdrop-blur-sm z-50 flex items-center justify-center p-4">
      <div className="bg-white rounded-xl shadow-2xl w-full max-w-md overflow-hidden animate-in fade-in zoom-in duration-200">
        <div className="p-6 border-b border-slate-100 flex justify-between items-center bg-slate-50">
          <h3 className="font-bold text-lg text-slate-800">New Transaction</h3>
          <button onClick={onClose} className="text-slate-400 hover:text-slate-600">
            <X size={20} />
          </button>
        </div>
        
        <form onSubmit={handleSubmit} className="p-6 space-y-4">
          <div className="grid grid-cols-2 gap-3 p-1 bg-slate-100 rounded-lg">
            <button
              type="button"
              onClick={() => setFormData({...formData, type: 'income'})}
              className={`py-2 text-sm font-medium rounded-md transition-all ${formData.type === 'income' ? 'bg-white text-emerald-600 shadow-sm' : 'text-slate-500 hover:text-slate-700'}`}
            >
              Income
            </button>
            <button
              type="button"
              onClick={() => setFormData({...formData, type: 'expense'})}
              className={`py-2 text-sm font-medium rounded-md transition-all ${formData.type === 'expense' ? 'bg-white text-rose-600 shadow-sm' : 'text-slate-500 hover:text-slate-700'}`}
            >
              Expense
            </button>
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Amount</label>
            <div className="relative">
              <span className="absolute left-3 top-2.5 text-slate-400">$</span>
              <input 
                type="number" 
                required
                className="w-full pl-8 pr-4 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition-all"
                placeholder="0.00"
                value={formData.amount}
                onChange={(e) => setFormData({...formData, amount: e.target.value})}
              />
            </div>
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Category</label>
            <select 
              className="w-full px-4 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none bg-white"
              value={formData.category}
              onChange={(e) => setFormData({...formData, category: e.target.value})}
              required
            >
              <option value="">Select a category</option>
              <option value="Salary">Salary</option>
              <option value="Freelance">Freelance</option>
              <option value="Food">Food & Dining</option>
              <option value="Rent">Rent & Utilities</option>
              <option value="Transport">Transport</option>
              <option value="Entertainment">Entertainment</option>
            </select>
          </div>

          <div>
            <label className="block text-sm font-medium text-slate-700 mb-1">Description (Optional)</label>
            <textarea 
              className="w-full px-4 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition-all resize-none"
              rows="2"
              placeholder="What was this for?"
              value={formData.description}
              onChange={(e) => setFormData({...formData, description: e.target.value})}
            ></textarea>
          </div>

          <button 
            type="submit" 
            className={`w-full py-2.5 rounded-lg font-semibold text-white shadow-md transition-all active:scale-95 mt-2 ${formData.type === 'income' ? 'bg-emerald-600 hover:bg-emerald-700' : 'bg-rose-600 hover:bg-rose-700'}`}
          >
            Add {formData.type === 'income' ? 'Income' : 'Expense'}
          </button>
        </form>
      </div>
    </div>
  );
};


// --- Main Home Application Component ---

const Home = () => {
  // State
  const [currentDate, setCurrentDate] = useState(new Date());
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [isSidebarOpen, setIsSidebarOpen] = useState(true);
  const [activeTab, setActiveTab] = useState('Dashboard');

  // Mock Data
  const [transactions, setTransactions] = useState([
    { id: 1, type: 'income', amount: 5000, category: 'Salary', date: new Date(2023, 10, 1) }, 
    { id: 2, type: 'expense', amount: 1200, category: 'Rent', date: new Date(2023, 10, 5) },
    { id: 3, type: 'expense', amount: 300, category: 'Groceries', date: new Date(2023, 10, 8) },
    { id: 4, type: 'income', amount: 200, category: 'Freelance', date: new Date(2023, 10, 15) },
    { id: 5, type: 'income', amount: 4500, category: 'Salary', date: new Date() },
    { id: 6, type: 'expense', amount: 800, category: 'Utilities', date: new Date() },
  ]);

  // Derived State
  const currentMonthTransactions = useMemo(() => {
    return transactions.filter(t => 
      t.date.getMonth() === currentDate.getMonth() &&
      t.date.getFullYear() === currentDate.getFullYear()
    );
  }, [transactions, currentDate]);

  const { totalIncome, totalExpense } = useMemo(() => {
    return currentMonthTransactions.reduce((acc, curr) => {
      if (curr.type === 'income') acc.totalIncome += Number(curr.amount);
      else acc.totalExpense += Number(curr.amount);
      return acc;
    }, { totalIncome: 0, totalExpense: 0 });
  }, [currentMonthTransactions]);

  const total = totalIncome + totalExpense;
  const incomePercentage = total === 0 ? 0 : (totalIncome / total) * 100;
  const expensePercentage = total === 0 ? 0 : (totalExpense / total) * 100;

  // Handlers
  const handleMonthChange = (direction) => {
    const newDate = new Date(currentDate);
    newDate.setMonth(currentDate.getMonth() + direction);
    setCurrentDate(newDate);
  };

  const handleCreateTransaction = (formData) => {
    if (!formData.amount || !formData.category) return;
    const newTransaction = {
      id: Date.now(),
      type: formData.type,
      amount: Number(formData.amount),
      category: formData.category,
      date: new Date(currentDate), 
      description: formData.description
    };
    setTransactions([...transactions, newTransaction]);
    setIsModalOpen(false);
  };

  return (
    <div className="flex h-screen bg-slate-50 font-sans text-slate-800 overflow-hidden">
      
      <Sidebar 
        isOpen={isSidebarOpen} 
        activeTab={activeTab} 
        onTabChange={setActiveTab} 
      />

      <main className="flex-1 flex flex-col h-screen overflow-hidden relative">
        <Header onMenuClick={() => setIsSidebarOpen(!isSidebarOpen)} />

        <div className="flex-1 overflow-y-auto p-4 md:p-8">
          
          <DateNavigator 
            date={currentDate} 
            onMonthChange={handleMonthChange} 
            onAddClick={() => setIsModalOpen(true)} 
          />

          <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
            <StatCard title="Total Income" amount={totalIncome} type="income" icon={TrendingUp} />
            <StatCard title="Total Expenses" amount={totalExpense} type="expense" icon={TrendingDown} />
            <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-100 flex flex-col justify-center">
              <p className="text-slate-500 text-sm font-medium mb-1">Net Balance</p>
              <h3 className={`text-2xl font-bold ${totalIncome - totalExpense >= 0 ? 'text-slate-800' : 'text-rose-600'}`}>
                ${(totalIncome - totalExpense).toLocaleString()}
              </h3>
            </div>
          </div>

          <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
            <PieChartOverview 
              total={total}
              totalIncome={totalIncome}
              totalExpense={totalExpense}
              incomePercentage={incomePercentage}
              expensePercentage={expensePercentage}
              balance={totalIncome - totalExpense}
            />
            <TransactionList transactions={currentMonthTransactions} />
          </div>
        </div>
      </main>

      <TransactionModal 
        isOpen={isModalOpen} 
        onClose={() => setIsModalOpen(false)} 
        onSubmit={handleCreateTransaction} 
      />
    </div>
  );
};

export default Home;