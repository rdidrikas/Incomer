import React, { useState } from 'react';
import { X, AlertCircle } from 'lucide-react';
import { useCategories } from '../../hooks/useCategories';

// Turns an enum name into a label: 'GOING_OUT' -> 'Going Out'
const toLabel = (name) => name
    .toLowerCase()
    .split('_')
    .map(word => word.charAt(0).toUpperCase() + word.slice(1))
    .join(' ');

const TransactionModal = ({ isOpen, onClose, onSubmit }) => {
    const categories = useCategories();

    const getTodayStr = () => new Date().toISOString().split('T')[0];

    const [formData, setFormData] = useState({
        type: 'expense',
        amount: '',
        category: '',
        description: '',
        date: getTodayStr()
    });

    if (!isOpen) return null;

    // Swaps active categories and resets selected category when toggling type
    const handleTypeChange = (newType) => {
        setFormData({ ...formData, type: newType, category: '' });
    };

    const handleSubmit = (e) => {
        e.preventDefault();
        onSubmit(formData);
        setFormData({ type: 'expense', amount: '', category: '', description: '', date: getTodayStr() });
    };

    const currentCategories = formData.type === 'income' ? categories.income : categories.expense;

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
                            onClick={() => handleTypeChange('income')}
                            className={`py-2 text-sm font-medium rounded-md transition-all ${
                                formData.type === 'income' ? 'bg-white text-emerald-600 shadow-sm' : 'text-slate-500 hover:text-slate-700'
                            }`}
                        >
                            Income
                        </button>
                        <button
                            type="button"
                            onClick={() => handleTypeChange('expense')}
                            className={`py-2 text-sm font-medium rounded-md transition-all ${
                                formData.type === 'expense' ? 'bg-white text-rose-600 shadow-sm' : 'text-slate-500 hover:text-slate-700'
                            }`}
                        >
                            Expense
                        </button>
                    </div>

                    <div>
                        <label className="block text-sm font-medium text-slate-700 mb-1">Date</label>
                        <input
                            type="date"
                            required
                            className="w-full px-4 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition-all bg-white"
                            value={formData.date}
                            onChange={(e) => setFormData({...formData, date: e.target.value})}
                        />
                    </div>

                    <div>
                        <label className="block text-sm font-medium text-slate-700 mb-1">Amount</label>
                        <div className="relative">
                            <span className="absolute left-3 top-2.5 text-slate-400">$</span>
                            <input
                                type="number"
                                step="0.01"
                                required
                                className="w-full pl-8 pr-4 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none transition-all"
                                placeholder="0.00"
                                value={formData.amount}
                                onChange={(e) => setFormData({...formData, amount: e.target.value})}
                            />
                        </div>
                    </div>

                    <div>
                        <label htmlFor="transaction-category" className="block text-sm font-medium text-slate-700 mb-1">Category</label>
                        <select
                            id="transaction-category"
                            className="w-full px-4 py-2 border border-slate-300 rounded-lg focus:ring-2 focus:ring-blue-500 focus:border-blue-500 outline-none bg-white disabled:bg-slate-100 disabled:text-slate-400"
                            value={formData.category}
                            onChange={(e) => setFormData({...formData, category: e.target.value})}
                            disabled={categories.status !== 'ready'}
                            required
                        >
                            <option value="">
                                {categories.status === 'loading' ? 'Loading categories...' : 'Select a category'}
                            </option>
                            {currentCategories.map((name) => (
                                <option key={name} value={name}>
                                    {toLabel(name)}
                                </option>
                            ))}
                        </select>
                        {categories.status === 'error' && (
                            <div role="alert" className="flex items-center gap-2 mt-2 p-3 bg-rose-50 text-rose-700 text-sm rounded-lg border border-rose-200">
                                <AlertCircle size={18} className="flex-shrink-0" />
                                <span className="flex-1">Could not load categories.</span>
                                <button type="button" onClick={categories.retry} className="font-semibold hover:underline">
                                    Try again
                                </button>
                            </div>
                        )}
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
                        disabled={categories.status !== 'ready'}
                        className={`w-full py-2.5 rounded-lg font-semibold text-white shadow-md transition-all active:scale-95 mt-2 disabled:bg-slate-300 ${
                            formData.type === 'income' ? 'bg-emerald-600 hover:bg-emerald-700' : 'bg-rose-600 hover:bg-rose-700'
                        }`}
                    >
                        Add {formData.type === 'income' ? 'Income' : 'Expense'}
                    </button>
                </form>
            </div>
        </div>
    );
};

export default TransactionModal;