import React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Cloud, Music, Car, Info } from 'lucide-react';

const GenerativeCanvas = ({ intent, threads }) => {
    // Mock generation of UI based on intent
    const renderContent = () => {
        switch (intent?.type) {
            case 'WEATHER':
                return (
                    <motion.div
                        initial={{ y: 20, opacity: 0 }}
                        animate={{ y: 0, opacity: 1 }}
                        exit={{ y: -20, opacity: 0 }}
                        className="glass-panel"
                        style={{ padding: '20px', width: '300px', display: 'flex', flexDirection: 'column', alignItems: 'center' }}
                    >
                        <Cloud size={48} color="#00f3ff" />
                        <h2 style={{ margin: '10px 0' }}>San Francisco</h2>
                        <div style={{ fontSize: '3rem', fontWeight: 'bold' }}>72°</div>
                        <p style={{ color: 'var(--text-secondary)' }}>Clear Sky</p>
                    </motion.div>
                );
            case 'MUSIC':
                return (
                    <motion.div
                        initial={{ scale: 0.9, opacity: 0 }}
                        animate={{ scale: 1, opacity: 1 }}
                        exit={{ scale: 0.9, opacity: 0 }}
                        className="glass-panel"
                        style={{ padding: '20px', width: '300px', display: 'flex', alignItems: 'center', gap: '15px' }}
                    >
                        <div style={{ width: 60, height: 60, background: '#333', borderRadius: '10px' }}></div>
                        <div>
                            <h3 style={{ margin: 0 }}>Neuro Beats</h3>
                            <p style={{ margin: 0, color: 'var(--text-secondary)', fontSize: '0.9rem' }}>AI Generated</p>
                        </div>
                        <Music size={24} style={{ marginLeft: 'auto', color: '#00f3ff' }} />
                    </motion.div>
                );
            case 'RIDE':
                return (
                    <motion.div
                        initial={{ x: -20, opacity: 0 }}
                        animate={{ x: 0, opacity: 1 }}
                        exit={{ x: 20, opacity: 0 }}
                        className="glass-panel"
                        style={{ padding: '20px', width: '320px' }}
                    >
                        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '15px' }}>
                            <h3>UberX</h3>
                            <span style={{ background: '#333', padding: '5px 10px', borderRadius: '15px', fontSize: '0.8rem' }}>4 min</span>
                        </div>
                        <div style={{ display: 'flex', alignItems: 'center', gap: '10px', color: 'var(--text-secondary)' }}>
                            <Car size={20} />
                            <span>To: Distrikt Hotel</span>
                        </div>
                        <button style={{ marginTop: '20px', width: '100%', padding: '12px', background: 'var(--accent-color)', border: 'none', borderRadius: '10px', fontWeight: 'bold', cursor: 'pointer' }}>
                            Confirm Ride ($14.52)
                        </button>
                    </motion.div>
                );
            case 'LAUNCH_APP':
                return (
                    <motion.div
                        initial={{ scale: 0.8, opacity: 0 }}
                        animate={{ scale: 1, opacity: 1 }}
                        className="glass-panel"
                        style={{ padding: '30px', width: '300px', textAlign: 'center', border: '1px solid #00f3ff' }}
                    >
                        <h2 style={{ color: '#00f3ff' }}>LAUNCHING...</h2>
                        <div style={{ fontSize: '2rem', margin: '20px 0' }}>🚀 {intent.targetApp}</div>
                        <div style={{ fontSize: '0.8rem', color: '#ccc' }}>
                            Takeover Protocol Active<br />
                            Bypassing Lock Screen...
                        </div>
                    </motion.div>
                );
            case 'GEN_AI':
                return (
                    <motion.div
                        initial={{ opacity: 0, scale: 0.9 }}
                        animate={{ opacity: 1, scale: 1 }}
                        exit={{ opacity: 0, scale: 0.9 }}
                        className="glass-panel"
                        style={{ padding: '20px', width: '320px', border: '1px solid #00ff88', boxShadow: '0 0 15px rgba(0,255,136,0.3)' }}
                    >
                        <h3 style={{ margin: '0 0 10px 0', color: '#00ff88' }}>MCP :: ANALYSIS</h3>
                        <div style={{ fontSize: '0.8rem', fontFamily: 'monospace', color: '#ccc' }}>
                            PROTOCOL_ID: {intent.protocolId}<br />
                            ROUTER: {intent.routedBy}<br />
                            STATUS: EXECUTING...
                        </div>
                    </motion.div>
                );
            case 'UNKNOWN':
                return (
                    <motion.div
                        initial={{ opacity: 0 }}
                        animate={{ opacity: 1 }}
                        exit={{ opacity: 0 }}
                        style={{ textAlign: 'center', color: 'var(--text-secondary)' }}
                    >
                        <Info size={32} style={{ marginBottom: '10px' }} />
                        <p>I didn't catch that. Try asking for weather, music, or a ride.</p>
                    </motion.div>
                );
            default:
                // Welcome / Idle state
                return null; // Don't render anything if no intent
        }
    };

    return (
        <div style={{ marginTop: '40px', minHeight: '200px', display: 'flex', flexDirection: 'column', alignItems: 'center', width: '100%' }}>
            <AnimatePresence mode="wait">
                {intent && (
                    <motion.div key={intent.type || 'unknown'} style={{ marginBottom: 20 }}>
                        {renderContent()}
                    </motion.div>
                )}
            </AnimatePresence>

            {/* Neural Threads Status */}
            {threads && threads.some(t => t.status === 'RUNNING') && (
                <motion.div
                    initial={{ opacity: 0 }} animate={{ opacity: 1 }}
                    style={{ width: '300px', fontSize: '0.8rem' }}
                >
                    <p style={{ color: 'var(--text-secondary)', marginBottom: 10 }}>ACTIVE PARALLEL THREADS</p>
                    {threads.map(thread => (
                        // Only show active or recently completed tasks to avoid clutter
                        (thread.status !== 'IDLE') && (
                            <div key={thread.id} style={{ display: 'flex', alignItems: 'center', marginBottom: 5 }}>
                                <span style={{ width: 80, color: '#00fbff' }}>THREAD {thread.id}</span>
                                <div style={{ flex: 1, height: 4, background: '#333', borderRadius: 2, marginRight: 10 }}>
                                    <div style={{
                                        width: `${thread.progress}%`,
                                        height: '100%',
                                        background: thread.status === 'COMPLETED' ? '#00ff88' : 'var(--accent-color)',
                                        borderRadius: 2
                                    }} />
                                </div>
                                <span style={{ width: 100, overflow: 'hidden', whiteSpace: 'nowrap', textOverflow: 'ellipsis' }}>
                                    {thread.task || 'IDLE'}
                                </span>
                            </div>
                        )
                    ))}
                </motion.div>
            )}
        </div>
    );
};

export default GenerativeCanvas;
