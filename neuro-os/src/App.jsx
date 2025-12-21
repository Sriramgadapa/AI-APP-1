import React, { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import Sidebar from './components/Sidebar';
import Terminal from './components/Terminal';
import NeuralVisualizer from './components/NeuralVisualizer';

// Mock API
const sendCommand = async (cmd) => {
  try {
    const res = await fetch('http://localhost:3000/api/command', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ command: cmd })
    });
    return await res.json();
  } catch (e) {
    console.warn("Backend offline, using simulation");
    return { success: true, response: `[SIMULATED] Processed: ${cmd}` };
  }
};

function App() {
  const [activeTab, setActiveTab] = useState('dashboard');
  const [logs, setLogs] = useState([]);

  const handleCommand = async (cmd) => {
    setLogs(prev => [...prev, { source: 'User', message: cmd, type: 'cmd' }]);

    // Simulate thinking delay
    setTimeout(async () => {
      const result = await sendCommand(cmd);
      setLogs(prev => [...prev, { source: 'Decagon', message: result.response, type: 'res' }]);
    }, 500);
  };

  return (
    <div className="flex h-screen bg-dark-bg text-white overflow-hidden p-4 font-sans selection:bg-primary/30">
      <Sidebar activeTab={activeTab} setActiveTab={setActiveTab} />

      <main className="flex-1 relative flex flex-col min-w-0">
        {/* Top Bar */}
        <header className="h-16 flex items-center justify-between px-6 border-b border-white/5 bg-slate-900/50 backdrop-blur rounded-t-xl mx-2 mt-2">
          <div className="flex items-center gap-4 text-xs font-mono text-slate-400">
            <span className="flex items-center gap-2">
              <span className="w-2 h-2 rounded-full bg-green-500 animate-pulse" />
              SYSTEM ONLINE
            </span>
            <span className="opacity-30">|</span>
            <span>UPTIME: 04:20:12</span>
          </div>
          <div className="text-xs text-slate-500">
            SECURE CONNECTION // ENCRYPTED
          </div>
        </header>

        {/* Content Area */}
        <div className="flex-1 p-6 relative">
          <AnimatePresence mode="wait">
            {activeTab === 'dashboard' && (
              <motion.div
                key="dashboard"
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -10 }}
                className="grid grid-cols-2 gap-6 h-full"
              >
                {/* Left Col: Neural Net + Status */}
                <div className="flex flex-col gap-6">
                  <section className="flex-1 glass-panel p-1 relative">
                    <NeuralVisualizer active={true} />
                  </section>
                  <section className="h-48 glass-panel p-6">
                    <h3 className="text-sm font-bold text-slate-400 mb-4">ACTIVE THREADS</h3>
                    <div className="space-y-3">
                      <ThreadBar label="Processing Core" width="75%" color="bg-blue-500" />
                      <ThreadBar label="Memory Bank" width="45%" color="bg-purple-500" />
                      <ThreadBar label="Network I/O" width="20%" color="bg-green-500" />
                    </div>
                  </section>
                </div>

                {/* Right Col: Terminal */}
                <div className="h-full">
                  <Terminal logs={logs} onCommand={handleCommand} />
                </div>
              </motion.div>
            )}

            {/* Placeholder for other tabs */}
            {activeTab !== 'dashboard' && (
              <motion.div
                key="placeholder"
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                className="h-full flex items-center justify-center glass-panel"
              >
                <div className="text-center">
                  <div className="text-6xl mb-4 opacity-20">🚧</div>
                  <h2 className="text-xl font-bold text-slate-300">MODULE UNDER CONSTRUCTION</h2>
                  <p className="text-slate-500 mt-2">This section is being compiled...</p>
                </div>
              </motion.div>
            )}
          </AnimatePresence>
        </div>
      </main>
    </div>
  );
}

const ThreadBar = ({ label, width, color }) => (
  <div>
    <div className="flex justify-between text-xs mb-1">
      <span className="text-slate-400">{label}</span>
      <span className="text-slate-500">{width}</span>
    </div>
    <div className="h-1.5 bg-slate-800 rounded-full overflow-hidden">
      <motion.div
        initial={{ width: 0 }}
        animate={{ width }}
        transition={{ duration: 1.5, ease: "easeOut" }}
        className={`h-full ${color}`}
      />
    </div>
  </div>
);

export default App;
