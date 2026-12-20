import React, { useState } from 'react';
import { Outlet } from 'react-router-dom';
import Sidebar from './Sidebar';
import Header from './Header';

// The frame around every logged-in page. It is exactly as tall as the window,
// so each page fills it with h-full and scrolls its own content.
const Layout = () => {
    const [isSidebarOpen, setIsSidebarOpen] = useState(true);

    return (
        <div className="flex h-screen bg-slate-50 font-sans text-slate-800 overflow-hidden">
            <Sidebar isOpen={isSidebarOpen} />

            <main className="flex-1 flex flex-col overflow-hidden">
                <Header onMenuClick={() => setIsSidebarOpen(!isSidebarOpen)} />

                <div className="flex-1 min-h-0">
                    <Outlet />
                </div>
            </main>
        </div>
    );
};

export default Layout;
