import React, { useState, useEffect } from 'react';
import { motion } from 'framer-motion';

const BootSequence = ({ onComplete }) => {
    const [logs, setLogs] = useState([]);
    const [permissionStep, setPermissionStep] = useState(0);

    const bootLogs = [
        "BIOS Check... OK",
        "Loading Kernel... OK",
        "Mounting File System... [5GB HALO MOUNTED]",
        "Initializing Neural Mesh... 1000 Transformers Active",
        "Establishing Secure Link...",
    ];

    useEffect(() => {
        let delay = 0;
        bootLogs.forEach((log, index) => {
            delay += Math.random() * 500 + 200;
            setTimeout(() => {
                setLogs(prev => [...prev, log]);
                if (index === bootLogs.length - 1) {
                    setTimeout(() => setPermissionStep(1), 800);
                }
            }, delay);
        });
    }, []);

    const handleGrant = () => {
        setPermissionStep(prev => prev + 1);
        if (permissionStep === 2) {
            setTimeout(onComplete, 1000);
        }
    };

    return (
        <div style={{
            position: 'fixed', top: 0, left: 0, width: '100%', height: '100%',
            background: 'black', color: '#00ff88', fontFamily: 'monospace',
            display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center',
            zIndex: 9999
        }}>
            <div style={{ width: '80%', maxWidth: '600px', textAlign: 'left' }}>
                {logs.map((log, i) => (
                    <div key={i} style={{ marginBottom: 5 }}>{`> ${log}`}</div>
                ))}
            </div>

            {permissionStep === 1 && (
                <motion.div
                    initial={{ opacity: 0 }} animate={{ opacity: 1 }}
                    style={{ marginTop: 40, border: '1px solid #00f3ff', padding: 20, textAlign: 'center' }}
                >
                    <h3 style={{ color: '#00f3ff' }}>SYSTEM PERMISSION REQUEST</h3>
                    <p>NeuroOS requires FULL ACCESS to storage and screen control.</p>
                    <button
                        onClick={handleGrant}
                        style={{ background: '#00f3ff', color: 'black', padding: '10px 20px', border: 'none', fontWeight: 'bold', cursor: 'pointer' }}
                    >
                        GRANT ROOT ACCESS
                    </button>
                </motion.div>
            )}

            {permissionStep === 2 && (
                <motion.div
                    initial={{ opacity: 0 }} animate={{ opacity: 1 }}
                    style={{ marginTop: 40, border: '1px solid #ff0055', padding: 20, textAlign: 'center' }}
                >
                    <h3 style={{ color: '#ff0055' }}>DEVICE TAKEOVER PROTOCOL</h3>
                    <p>NeuroOS will now override default launcher.</p>
                    <button
                        onClick={handleGrant}
                        style={{ background: '#ff0055', color: 'white', padding: '10px 20px', border: 'none', fontWeight: 'bold', cursor: 'pointer' }}
                    >
                        CONFIRM PROTOCOL
                    </button>
                </motion.div>
            )}
            {permissionStep === 3 && (
                <h2 style={{ marginTop: 40, color: 'white' }}>WELCOME TO NEURO_OS</h2>
            )}
        </div>
    );
};

export default BootSequence;
