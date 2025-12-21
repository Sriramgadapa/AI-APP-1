import React from 'react';
import { motion } from 'framer-motion';

const Sidebar = ({ activeTab, setActiveTab }) => {
    const menuItems = [
        { id: 'dashboard', label: 'DASHBOARD', icon: '⚡' },
        { id: 'terminal', label: 'TERMINAL', icon: '>_' },
        { id: 'neural', label: 'HIVE MIND', icon: '🧠' },
        { id: 'files', label: 'DATA BANK', icon: '💾' },
        { id: 'settings', label: 'SYSTEM', icon: '⚙️' },
    ];

    return (
        <motion.div
            initial={{ x: -50, opacity: 0 }}
            animate={{ x: 0, opacity: 1 }}
            className="w-64 h-full glass-panel border-r border-white/5 flex flex-col p-4 mr-4"
        >
            <div className="mb-8 flex items-center gap-3 px-2">
                <div className="w-8 h-8 rounded bg-gradient-to-br from-blue-500 to-purple-600 flex items-center justify-center font-bold text-white shadow-lg shadow-blue-500/30">N</div>
                <div>
                    <h2 className="font-mono font-bold tracking-widest text-slate-100">NEURO</h2>
                    <div className="text-[10px] text-slate-500 tracking-[0.2em]">OS v2.0</div>
                </div>
            </div>

            <nav className="flex-1 space-y-2">
                {menuItems.map((item) => (
                    <button
                        key={item.id}
                        onClick={() => setActiveTab(item.id)}
                        className={`w-full text-left px-4 py-3 rounded-lg flex items-center gap-3 transition-all duration-200 group relative overflow-hidden ${activeTab === item.id
                                ? 'bg-primary/20 text-white shadow-[0_0_15px_rgba(37,99,235,0.2)] border border-primary/30'
                                : 'text-slate-400 hover:bg-white/5 hover:text-slate-200'
                            }`}
                    >
                        {activeTab === item.id && (
                            <motion.div
                                layoutId="active-pill"
                                className="absolute left-0 top-0 bottom-0 w-1 bg-primary"
                            />
                        )}
                        <span className="text-lg opacity-80 group-hover:scale-110 transition-transform">{item.icon}</span>
                        <span className="font-mono text-sm tracking-wide">{item.label}</span>
                    </button>
                ))}
            </nav>

            <div className="mt-auto pt-4 border-t border-white/5">
                <div className="flex items-center gap-3 p-3 rounded-lg bg-black/20 border border-white/5">
                    <div className="w-8 h-8 rounded-full bg-slate-700 flex items-center justify-center text-xs">👤</div>
                    <div>
                        <div className="text-xs text-slate-300 font-bold">ADMIN USER</div>
                        <div className="text-[10px] text-green-500 flex items-center gap-1">
                            <span className="w-1.5 h-1.5 rounded-full bg-green-500 animate-pulse" />
                            CONNECTED
                        </div>
                    </div>
                </div>
            </div>
        </motion.div>
    );
};

export default Sidebar;
