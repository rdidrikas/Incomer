import React, {useState, useEffect, useMemo} from 'react';
import { getTransactions, addTransaction } from '../api';
import Sidebar from '../components/ui/Sidebar';
import Header from '../components/ui/Header';
import { formatCurrency } from '../utils/formatCurrency';
import DateNavigator from '../components/budget_views/DateNavigator';
import StatCard from '../components/budget_views/StatCard';
import PieChartOverview from '../components/budget_views/PieChartOverview';
import CategoryBreakdown from '../components/budget_views/CategoryBreakdown';
import TransactionList from '../components/transactions/TransactionList';
import TransactionModal from '../components/transactions/TransactionModal';
import {TrendingUp, TrendingDown, Upload} from 'lucide-react';
import CsvImportModal from '../components/transactions/CsvImportModal';

const Home = () => {
    // State
    const [currentDate, setCurrentDate] = useState(new Date());
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [isSidebarOpen, setIsSidebarOpen] = useState(true);
    const [activeTab, setActiveTab] = useState('Dashboard');
    const [isCsvModalOpen, setIsCsvModalOpen] = useState(false);
    const [loading, setLoading] = useState(true);

    // Initialize transactions as an empty array instead of mock data
    const [transactions, setTransactions] = useState([]);

    // Get current logged-in user ID saved during auth/login
    const userId = localStorage.getItem('userId');

    const parseLocalDate = (dateString) => {
        if (!dateString) return new Date();
        // If it's already an array or object, return it or handle accordingly
        if (typeof dateString !== 'string') return new Date(dateString);

        const dateOnly = dateString.split('T')[0];
        const [year, month, day] = dateOnly.split('-').map(Number);
        return new Date(year, month - 1, day);
    };

    const fetchTransactions = async () => {
        try {
            const data = await getTransactions(userId);
            const formattedData = data.map(tx => ({
                ...tx,
                date: parseLocalDate(tx.date)
            }));
            setTransactions(formattedData);
        } catch (error) {
            console.error('Failed to fetch transactions from DB:', error);
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        if (userId) {
            fetchTransactions();
        } else {
            setLoading(false);
        }
    }, [userId]);

    // Derived State
    const currentMonthTransactions = useMemo(() => {
        return transactions.filter(t =>
            t.date.getMonth() === currentDate.getMonth() &&
            t.date.getFullYear() === currentDate.getFullYear()
        );
    }, [transactions, currentDate]);

    const {totalIncome, totalExpense} = useMemo(() => {
        return currentMonthTransactions.reduce((acc, curr) => {
            if (curr.type === 'income') acc.totalIncome += Number(curr.amount);
            else acc.totalExpense += Number(curr.amount);
            return acc;
        }, {totalIncome: 0, totalExpense: 0});
    }, [currentMonthTransactions]);

    // Expenses added up per category, largest first
    const spendingByCategory = useMemo(() => {
        const amounts = {};
        for (const t of currentMonthTransactions) {
            if (t.type !== 'expense') continue;
            amounts[t.category] = (amounts[t.category] || 0) + Number(t.amount);
        }
        return Object.entries(amounts)
            .map(([category, amount]) => ({category, amount}))
            .sort((a, b) => b.amount - a.amount);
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

    const handleCreateTransaction = async (formData) => {
        if (!formData.amount || !formData.category || !formData.date) return;

        const payload = {
            id: 0, // Dummy ID to prevent backend mapping failures,
            userId: Number(userId),
            type: formData.type,
            amount: Number(formData.amount),
            category: formData.category,
            description: formData.description,
            date: formData.date,
        };

        try {
            const saved = await addTransaction(payload);

            // Construct object with backend ID and parsed Date object
            const newTx = {
                ...saved,
                date: parseLocalDate(saved.date)
            };

            setTransactions(prev => [...prev, newTx]);
            setIsModalOpen(false);
        } catch (error) {
            console.error('Failed to create transaction:', error);
            alert('Error saving transaction to database.');
        }
    };
    if (loading) {
        return (
            <div className="flex h-screen items-center justify-center bg-slate-50 text-slate-500 font-medium">
                Loading financial data...
            </div>
        );
    }

    return (
        <div className="flex h-screen bg-slate-50 font-sans text-slate-800 overflow-hidden">

            <Sidebar
                isOpen={isSidebarOpen}
                activeTab={activeTab}
                onTabChange={setActiveTab}
            />

            <main className="flex-1 flex flex-col h-screen overflow-hidden relative">
                <Header onMenuClick={() => setIsSidebarOpen(!isSidebarOpen)}/>

                <div className="flex-1 overflow-y-auto p-4 md:p-8">

                    <div className="flex flex-col sm:flex-row justify-between items-stretch sm:items-center gap-4 mb-6">
                        <DateNavigator
                            date={currentDate}
                            onMonthChange={handleMonthChange}
                            onAddClick={() => setIsModalOpen(true)}
                        />

                        {/* 5. CSV Import Button */}
                        <button
                            onClick={() => setIsCsvModalOpen(true)}
                            className="flex items-center justify-center gap-2 bg-slate-800 hover:bg-slate-700 text-white font-medium px-4 py-2.5 rounded-xl shadow-sm transition-all"
                        >
                            <Upload size={18} />
                            <span>Import CSV</span>
                        </button>
                    </div>

                    <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
                        <StatCard title="Total Income" amount={totalIncome} type="income" icon={TrendingUp}/>
                        <StatCard title="Total Expenses" amount={totalExpense} type="expense" icon={TrendingDown}/>
                        <div
                            className="bg-white p-6 rounded-xl shadow-sm border border-slate-100 flex flex-col justify-center">
                            <p className="text-slate-500 text-sm font-medium mb-1">Net Balance</p>
                            <h3 className={`text-2xl font-bold ${totalIncome - totalExpense >= 0 ? 'text-slate-800' : 'text-rose-600'}`}>
                                {formatCurrency(totalIncome - totalExpense)}
                            </h3>
                        </div>
                    </div>

                    <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
                        <PieChartOverview
                            total={total}
                            totalIncome={formatCurrency(totalIncome)}
                            totalExpense={formatCurrency(totalExpense)}
                            incomePercentage={incomePercentage}
                            expensePercentage={expensePercentage}
                            balance={formatCurrency(totalIncome - totalExpense)}
                        />
                        <TransactionList transactions={currentMonthTransactions}/>
                        <CategoryBreakdown spending={spendingByCategory} totalExpense={totalExpense}/>
                    </div>
                </div>
            </main>

            <TransactionModal
                isOpen={isModalOpen}
                onClose={() => setIsModalOpen(false)}
                onSubmit={handleCreateTransaction}
            />

            <CsvImportModal
                isOpen={isCsvModalOpen}
                onClose={() => setIsCsvModalOpen(false)}
                onImportSuccess={fetchTransactions}
            />
        </div>
    );
};

export default Home;