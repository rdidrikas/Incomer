import React from 'react';
import { Menu } from 'lucide-react';

const Header = ({ onMenuClick, userInitials = "RD" }) => (
  <header className="h-16 bg-white border-b border-slate-200 flex items-center justify-between px-6 shrink-0">
    <button onClick={onMenuClick} className="md:hidden p-2 text-slate-600">
      <Menu size={24} />
    </button>
    <h2 className="text-lg font-semibold text-slate-700 hidden md:block">Dashboard</h2>
    <div className="flex items-center gap-4">
       <div className="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center text-blue-700 font-bold text-sm">
         {userInitials}
       </div>
    </div>
  </header>
);

export default Header;