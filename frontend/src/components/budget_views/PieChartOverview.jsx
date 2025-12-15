import React from 'react';

const PieChartOverview = ({ total, totalIncome, totalExpense, incomePercentage, expensePercentage, balance }) => {
  if (total === 0) {
    return (
      <div className="lg:col-span-2 bg-white p-6 rounded-xl shadow-sm border border-slate-200 flex flex-col items-center justify-center min-h-[400px]">
        <h3 className="text-lg font-semibold text-slate-700 mb-8 self-start w-full">Financial Overview</h3>
        <div className="text-center text-slate-400 py-12">
          <div className="w-48 h-48 rounded-full border-4 border-slate-100 mx-auto mb-4 flex items-center justify-center bg-slate-50">
            No Data
          </div>
          <p>No transactions for this month</p>
        </div>
      </div>
    );
  }

  return (
    <div className="lg:col-span-2 bg-white p-6 rounded-xl shadow-sm border border-slate-200 flex flex-col items-center justify-center min-h-[400px]">
      <h3 className="text-lg font-semibold text-slate-700 mb-8 self-start w-full">Financial Overview</h3>
      
      <div className="relative w-64 h-64 md:w-80 md:h-80">
        <div 
          className="w-full h-full rounded-full transition-all duration-500 ease-out"
          style={{
            background: `conic-gradient(
              #10b981 0deg ${incomePercentage * 3.6}deg, 
              #f43f5e ${incomePercentage * 3.6}deg 360deg
            )`
          }}
        ></div>
        <div className="absolute inset-0 m-auto w-4/5 h-4/5 bg-white rounded-full flex flex-col items-center justify-center shadow-inner">
          <span className="text-slate-400 text-sm font-medium">Balance</span>
          <span className="text-2xl font-bold text-slate-800">
            ${balance.toLocaleString()}
          </span>
        </div>
      </div>

      <div className="flex gap-8 mt-8">
        <div className="flex items-center gap-2">
          <div className="w-3 h-3 rounded-full bg-emerald-500"></div>
          <span className="text-slate-600 font-medium">Income ({Math.round(incomePercentage)}%)</span>
        </div>
        <div className="flex items-center gap-2">
          <div className="w-3 h-3 rounded-full bg-rose-500"></div>
          <span className="text-slate-600 font-medium">Expenses ({Math.round(expensePercentage)}%)</span>
        </div>
      </div>
    </div>
  );
};

export default PieChartOverview;