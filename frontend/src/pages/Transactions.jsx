import React, { useState, useEffect } from 'react';
import axios from 'axios';
import { Search, Edit2, Trash2 } from 'lucide-react';
import {formatCurrency} from "../utils/formatCurrency.js";

const Transactions = () => {
    const [transactions, setTransactions] = useState([]);
    const [searchTerm, setSearchTerm] = useState('');
    const userId = localStorage.getItem('userId');

    useEffect(() => {
        const fetchAllTransactions = async () => {
            try {
                // Assuming you create a new endpoint or reuse the existing one without date filters
                const response = await axios.get('/api/transaction/getTransactions', {
                    params: { accountId: userId }
                });
                setTransactions(response.data);
            } catch (error) {
                console.error('Failed to fetch transactions:', error);
            }
        };
        if (userId) fetchAllTransactions();
    }, [userId]);

    const filteredTransactions = transactions.filter(t =>
        t.category.toLowerCase().includes(searchTerm.toLowerCase()) ||
        (t.description && t.description.toLowerCase().includes(searchTerm.toLowerCase()))
    );

    const handleDelete = async (id, type) => {
        if (!window.confirm('Delete this transaction?')) return;
        try {
            await axios.delete(`/api/transaction/${id}`, {
                params: {dbType: type}
            });
            setTransactions(transactions.filter(t => t.id !== id));
        } catch (error) {
            console.error('Error deleting:', error);
        }
    };

    return (
        <div className="p-8 h-full flex flex-col bg-slate-50">
            <div className="flex justify-between items-center mb-6">
                <h2 className="text-2xl font-bold text-slate-800">All Transactions</h2>
                <div className="relative">
                    <Search className="absolute left-3 top-2.5 text-slate-400" size={18} />
                    <input
                        type="text"
                        placeholder="Search category or description..."
                        className="pl-10 pr-4 py-2 border border-slate-200 rounded-lg focus:ring-2 focus:ring-blue-500 outline-none"
                        value={searchTerm}
                        onChange={(e) => setSearchTerm(e.target.value)}
                    />
                </div>
            </div>

            <div className="bg-white rounded-xl shadow-sm border border-slate-200 overflow-hidden flex-1">
                <table className="w-full text-left border-collapse">
                    <thead className="bg-slate-50 border-b border-slate-200 text-slate-600">
                    <tr>
                        <th className="p-4 font-medium">Date</th>
                        <th className="p-4 font-medium">Category</th>
                        <th className="p-4 font-medium">Description</th>
                        <th className="p-4 font-medium">Amount</th>
                        <th className="p-4 font-medium text-right">Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    {filteredTransactions.map((t) => (
                        <tr key={t.id} className="border-b border-slate-100 hover:bg-slate-50 transition-colors">
                            <td className="p-4 text-slate-700">{new Date(t.date).toLocaleDateString()}</td>
                            <td className="p-4 font-medium text-slate-800">{t.category}</td>
                            <td className="p-4 text-slate-500">{t.description || '-'}</td>
                            <td className={`p-4 font-bold ${t.type === 'income' ? 'text-emerald-600' : 'text-rose-600'}`}>
                                {t.type === 'income' ? '+' : '-'}{formatCurrency(t.amount)}
                            </td>
                            <td className="p-4 flex justify-end gap-3">
                                <button className="text-slate-400 hover:text-blue-600 transition-colors"><Edit2 size={18} /></button>
                                <button onClick={() => handleDelete(t.id, t.type)} className="text-slate-400 hover:text-rose-600 transition-colors"><Trash2 size={18} /></button>
                            </td>
                        </tr>
                    ))}
                    </tbody>
                </table>
            </div>
        </div>
    );
};

export default Transactions;