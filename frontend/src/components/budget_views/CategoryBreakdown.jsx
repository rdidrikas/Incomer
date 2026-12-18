import React from 'react';
import { Receipt } from 'lucide-react';
import { formatCurrency } from '../../utils/formatCurrency';
import { categoryLabel } from '../../utils/categoryLabel';

// spending is a list of { category, amount }, sorted largest first
const CategoryBreakdown = ({ spending, totalExpense }) => (
    <div className="lg:col-span-3 bg-white p-6 rounded-xl shadow-sm border border-slate-200">
        <h3 className="text-lg font-semibold text-slate-700 mb-4">Spending by Category</h3>

        {spending.length === 0 ? (
            <div className="text-center text-slate-400 py-8">
                <Receipt size={32} className="mx-auto mb-2" />
                <p>No expenses for this month</p>
            </div>
        ) : (
            <ul className="space-y-4">
                {spending.map(({ category, amount }) => {
                    const share = totalExpense === 0 ? 0 : (amount / totalExpense) * 100;
                    return (
                        <li key={category}>
                            <div className="flex items-center justify-between mb-1">
                                <span className="font-medium text-slate-800">{categoryLabel(category)}</span>
                                <span className="text-slate-600">
                                    <span className="font-semibold text-rose-600">{formatCurrency(amount)}</span>
                                    <span className="ml-2 text-sm">({Math.round(share)}%)</span>
                                </span>
                            </div>
                            <div className="h-2 rounded-full bg-slate-100" aria-hidden="true">
                                <div
                                    className="h-2 rounded-full bg-rose-500 transition-all duration-500 ease-out"
                                    style={{ width: `${share}%` }}
                                ></div>
                            </div>
                        </li>
                    );
                })}
            </ul>
        )}
    </div>
);

export default CategoryBreakdown;
