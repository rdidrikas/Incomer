import React from 'react';
import { ChevronLeft, ChevronRight, Plus } from 'lucide-react';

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

export default DateNavigator;