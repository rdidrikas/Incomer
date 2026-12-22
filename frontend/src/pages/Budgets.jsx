import React, { useState, useEffect } from 'react';
import { AlertCircle } from 'lucide-react';
import { formatCurrency } from '../utils/formatCurrency';

const Budgets = () => {
    // In a real app, fetch budgets and current month transactions from your Spring backend
    const [budgets, setBudgets] = useState([
        { id: 1, category: 'GROCERIES', limit: 500, spent: 420 },
        { id: 2, category: 'ENTERTAINMENT', limit: 150, spent: 160 }, // Over budget example
        { id: 3, category: 'UTILITIES', limit: 200, spent: 85 }
    ]);

    const calculatePercentage = (spent, limit) => Math.min((spent / limit) * 100, 100);

    const getProgressBarColor = (percentage) => {
        if (percentage >= 100) return 'bg-rose-500';
        if (percentage >= 80) return 'bg-amber-400';
        return 'bg-emerald-500';
    };

    return (
        <div className="p-8 h-full overflow-y-auto bg-slate-50">
            <div className="flex justify-between items-center mb-8">
                <div>
                    <h2 className="text-2xl font-bold text-slate-800">Monthly Budgets</h2>
                    <p className="text-slate-500 mt-1">Track your spending limits</p>
                </div>
                <button className="bg-blue-600 text-white px-4 py-2 rounded-lg font-medium hover:bg-blue-700 transition-colors">
                    + New Budget
                </button>
            </div>

            <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                {budgets.map((budget) => {
                    const percentage = calculatePercentage(budget.spent, budget.limit);
                    const isOver = budget.spent > budget.limit;

                    return (
                        <div key={budget.id} className="bg-white p-6 rounded-xl shadow-sm border border-slate-200">
                            <div className="flex justify-between items-start mb-4">
                                <h3 className="font-semibold text-slate-800 capitalize">
                                    {budget.category.toLowerCase()}
                                </h3>
                                {isOver && <AlertCircle size={20} className="text-rose-500" />}
                            </div>

                            <div className="flex justify-between items-end mb-2">
                                <span className="text-2xl font-bold text-slate-800">{formatCurrency(budget.spent)}</span>
                                <span className="text-sm text-slate-500 font-medium">of {formatCurrency(budget.limit)}</span>
                            </div>

                            {/* Progress Bar Track */}
                            <div className="w-full h-3 bg-slate-100 rounded-full overflow-hidden">
                                {/* Progress Bar Fill */}
                                <div
                                    className={`h-full transition-all duration-500 ${getProgressBarColor(percentage)}`}
                                    style={{ width: `${percentage}%` }}
                                ></div>
                            </div>

                            <p className={`text-sm mt-3 font-medium ${isOver ? 'text-rose-600' : 'text-slate-500'}`}>
                                {isOver
                                    ? `Over budget by ${formatCurrency(budget.spent - budget.limit)}`
                                    : `${formatCurrency(budget.limit - budget.spent)} remaining`}
                            </p>
                        </div>
                    );
                })}
            </div>
        </div>
    );
};

export default Budgets;