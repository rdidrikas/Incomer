import React from 'react';
import {formatCurrency} from "../../utils/formatCurrency.js";

const StatCard = ({ title, amount, type, icon: Icon }) => (
  <div className="bg-white p-6 rounded-xl shadow-sm border border-slate-100 flex items-center justify-between">
    <div>
      <p className="text-slate-500 text-sm font-medium mb-1">{title}</p>
      <h3 className={`text-2xl font-bold ${type === 'income' ? 'text-emerald-600' : 'text-rose-600'}`}>
        {formatCurrency(amount)}
      </h3>
    </div>
    <div className={`p-3 rounded-full ${type === 'income' ? 'bg-emerald-100 text-emerald-600' : 'bg-rose-100 text-rose-600'}`}>
      <Icon size={24} />
    </div>
  </div>
);

export default StatCard;