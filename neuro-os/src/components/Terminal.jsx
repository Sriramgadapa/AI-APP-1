import React, { useState, useEffect, useRef } from 'react';
import { motion, AnimatePresence } from 'framer-motion';

const Terminal = ({ logs, onCommand }) => {
    const [input, setInput] = useState('');
    const scrollRef = useRef(null);

    useEffect(() => {
        if (scrollRef.current) {
            scrollRef.current.scrollTop = scrollRef.current.scrollHeight;
        }
    }, [logs]);

    const handleSubmit = (e) => {
        e.preventDefault();
        if (!input.trim()) return;
        onCommand(input);
        setInput('');
    };

    return (
        <div className="flex flex-col h-full bg-black/40 rounded-xl overflow-hidden border border-white/10 font-mono text-sm relative group">
            {/* Scanline Effect */}
            <div className="absolute inset-0 bg-gradient-to-b from-transparent to-black/10 pointer-events-none opacity-50 bg-[length:100%_4px]" />

            <div className="bg-slate-900/80 px-4 py-2 flex items-center gap-2 border-b border-white/5">
                <div className="w-3 h-3 rounded-full bg-red-500/50" />
                <div className="w-3 h-3 rounded-full bg-yellow-500/50" />
                <div className="w-3 h-3 rounded-full bg-green-500/50" />
                <span className="ml-2 text-xs text-slate-500">root@neuro-core:~</span>
            </div>

            <div className="flex-1 overflow-y-auto p-4 space-y-2 scrollbar-thin scrollbar-thumb-white/10" ref={scrollRef}>
                <div className="text-slate-500 mb-4">
                    NeuroOS Kernel v2.4.1 initialized...<br />
                    Connected to Decagon Hive Mind...<br />
                    Type 'help' for available commands.
                </div>

                <AnimatePresence>
                    {logs.map((log, i) => (
                        <motion.div
                            key={i}
                            initial={{ opacity: 0, x: -10 }}
                            animate={{ opacity: 1, x: 0 }}
                            className={`${log.type === 'cmd' ? 'text-blue-400 mt-4' : 'text-slate-300'}`}
                        >
                            {log.type === 'cmd' ? (
                                <span className="font-bold flex gap-2">
                                    <span className="text-green-500">➜</span>
                                    <span>{log.message}</span>
                                </span>
                            ) : (
                                <span className="pl-6 block opacity-90">{log.message}</span>
                            )}
                        </motion.div>
                    ))}
                </AnimatePresence>
            </div>

            <form onSubmit={handleSubmit} className="p-4 bg-slate-900/50 border-t border-white/5 flex gap-2">
                <span className="text-green-500 animate-pulse">➜</span>
                <input
                    type="text"
                    value={input}
                    onChange={(e) => setInput(e.target.value)}
                    className="flex-1 bg-transparent border-none outline-none text-blue-400 placeholder-slate-600 font-bold"
                    placeholder="Enter command..."
                    autoFocus
                />
            </form>
        </div>
    );
};

export default Terminal;
