import React from 'react';
import { TrendingUp, TrendingDown } from 'lucide-react';
import {formatCurrency} from "../../utils/formatCurrency.js";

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
              {t.type === 'income' ? '+' : '-'}${formatCurrency(t.amount)}
            </span>
          </div>
        ))
      )}
    </div>
  </div>
);

export default TransactionList;