import React from 'react';
import { useNavigate, useLocation } from 'react-router-dom';
import {
    LayoutDashboard,
    Wallet,
    ArrowRightLeft,
    Settings,
    LogOut
} from 'lucide-react';

const Sidebar = ({ isOpen }) => {
    const navigate = useNavigate();
    const location = useLocation();

    // Map each item to its corresponding route in App.jsx
    const menuItems = [
        { name: 'Dashboard', path: '/', icon: LayoutDashboard },
        { name: 'Transactions', path: '/transactions', icon: ArrowRightLeft },
        { name: 'Budgets', path: '/budgets', icon: Wallet },
        { name: 'Settings', path: '/settings', icon: Settings } // Assuming you add this route later
    ];

    const handleLogout = () => {
        localStorage.removeItem('isLoggedIn');
        localStorage.removeItem('userId');
        localStorage.removeItem('userEmail');
        navigate('/login', { replace: true });
    };

    return (
        <aside className={`${isOpen ? 'w-64' : 'w-0'} transition-all duration-300 bg-slate-900 text-white hidden md:flex flex-col`}>
            <div className="p-6 flex items-center gap-3">
                <div className="w-8 h-8 bg-blue-500 rounded-lg flex items-center justify-center font-bold">ET</div>
                <span className="text-xl font-bold tracking-tight">ExpenseTracker</span>
            </div>

            <nav className="flex-1 px-4 py-4 space-y-2">
                {menuItems.map((item) => {
                    const Icon = item.icon;
                    // Check if the current URL matches the item's path
                    const isActive = location.pathname === item.path;

                    return (
                        <button
                            key={item.name}
                            onClick={() => navigate(item.path)}
                            className={`w-full flex items-center gap-3 px-4 py-3 rounded-lg text-sm font-medium transition-colors ${
                                isActive
                                    ? 'bg-blue-600 text-white'
                                    : 'text-slate-400 hover:bg-slate-800 hover:text-white'
                            }`}
                        >
                            <Icon size={18} />
                            {item.name}
                        </button>
                    );
                })}
            </nav>

            <div className="p-4 border-t border-slate-800">
                <button
                    onClick={handleLogout}
                    className="flex items-center gap-3 px-4 py-2 text-slate-400 hover:text-white text-sm font-medium w-full">
                    <LogOut size={18} />
                    <span>Sign Out</span>
                </button>
            </div>
        </aside>
    );
};

export default Sidebar;