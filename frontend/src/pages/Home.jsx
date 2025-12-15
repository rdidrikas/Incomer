import React, { useState, useMemo } from 'react';
import Sidebar from '../components/ui/Sidebar';
import Header from '../components/ui/Header';
import DateNavigator from '../components/budget_views/DateNavigator';
import StatCard from '../components/budget_views/StatCard';
import PieChartOverview from '../components/budget_views/PieChartOverview';
import TransactionList from '../components/transactions/TransactionList';
import TransactionModal from '../components/transactions/TransactionModal';
import { TrendingUp, TrendingDown } from 'lucide-react';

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