import React from 'react';
import { useLocation } from 'react-router-dom';
import { Menu } from 'lucide-react';
import { menuItems } from './Sidebar';

const Header = ({ onMenuClick, userInitials = "RD" }) => {
  const { pathname } = useLocation();
  const title = menuItems.find((item) => item.path === pathname)?.name;

  return (
    <header className="h-16 bg-white border-b border-slate-200 flex items-center justify-between px-6 shrink-0">
      <div className="flex items-center gap-4">
        {/* Below md there is no sidebar to open */}
        <button onClick={onMenuClick} className="hidden md:block p-2 text-slate-600">
          <Menu size={24} />
        </button>
        <h2 className="text-lg font-semibold text-slate-700">{title}</h2>
      </div>
      <div className="flex items-center gap-4">
        <div className="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center text-blue-700 font-bold text-sm">
          {userInitials}
        </div>
      </div>
    </header>
  );
};

export default Header;