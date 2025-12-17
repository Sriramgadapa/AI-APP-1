import React, { useState, useEffect, useRef } from 'react';
import NeuralMesh from './NeuralMesh';
import Orb from './Orb';
import GenerativeCanvas from './GenerativeCanvas';
import useVoiceInput from '../hooks/useVoiceInput';
import { Mic } from 'lucide-react';

import SimulatedOrchestrator from '../services/SimulatedOrchestrator';
import { DataSpaceManager } from '../services/DataSpaceManager';

const VoiceShell = () => {
    const [status, setStatus] = useState('idle'); // idle, listening, processing, speaking
    const [currentIntent, setCurrentIntent] = useState(null);
    const [debugTranscript, setDebugTranscript] = useState('');
    const [threads, setThreads] = useState([]);
    const orchestratorRef = useRef(null);
    const dataManagerRef = useRef(new DataSpaceManager());

    useEffect(() => {
        // 1. Boot Orchestrator (Compute)
        const orchestrator = new SimulatedOrchestrator((updatedThreads) => {
            setThreads(updatedThreads);
        });
        orchestrator.start();
        orchestratorRef.current = orchestrator;

        // 2. Boot Data Space (Storage)
        dataManagerRef.current.initializeHaloSpace().then(() => {
            // System Ready
        });

        // Boot up demo
        orchestrator.dispatchParallel(['Boot_Kernel', 'Load_Weights', 'Init_Neural_Mesh', 'Mount_Halo_Storage']);
    }, []);

    // MCP Initialization
    const mcpRef = useRef(null);

    const handleVoiceResult = (transcript) => {
        setDebugTranscript(transcript);
        setStatus('processing');

        const process = async () => {
            // 1. Initialize MCP if needed
            if (!mcpRef.current) {
                const { MCPRouter } = await import('../services/MCPRouter');
                mcpRef.current = new MCPRouter();
            }

            // 2. Route via MCP
            const intent = await mcpRef.current.route(transcript);
            setCurrentIntent(intent);
            setStatus('speaking');

            // 3. Trigger parallel tasks based on intent (Orchestrator syncs with MCP)
            if (orchestratorRef.current) {
                // General IA task for unknown intents
                if (intent.type === 'GEN_AI' || intent.type === 'LAUNCH_APP') {
                    // Dynamic Task Injection from MCP
                    const tasksToRun = intent.generatedTasks || ['Analyze_Input', 'Query_Knowledge_Base'];
                    orchestratorRef.current.dispatchParallel(tasksToRun);
                }
                if (intent.type === 'WEATHER') orchestratorRef.current.dispatchParallel(['Fetch_API', 'Parse_JSON', 'Gen_UI_Cloud']);
                if (intent.type === 'MUSIC') orchestratorRef.current.dispatchParallel(['Auth_Spotify', 'Search_Audio', 'Buffer_Stream', 'Optimize_Audio']);
                if (intent.type === 'RIDE') orchestratorRef.current.dispatchParallel(['Locate_GPS', 'Ping_Uber', 'Price_Compare', 'Decrypt_Token', 'Gen_Map_View']);
                if (intent.type === 'SYSTEM') orchestratorRef.current.dispatchParallel(['Run_Diagnostics', 'Check_Neural_Mesh', 'Ping_Servers']);
            }

            // 4. Speak response
            window.speechSynthesis.cancel();
            const utterance = new SpeechSynthesisUtterance(intent.response);
            utterance.rate = 1.2;
            utterance.pitch = 1.0;
            utterance.onend = () => setStatus('idle');
            window.speechSynthesis.speak(utterance);
        };

        process();
    };

    const { isListening, transcript, startListening, stopListening } = useVoiceInput(handleVoiceResult);

    // Sync hook state with component status
    useEffect(() => {
        if (isListening && status !== 'listening') {
            setStatus('listening');
        } else if (!isListening && status === 'listening') {
            // If stopped without result (timeout or manual), go back to idle
            // But if we are processing, don't reset
            // This is a bit tricky, relying on handleVoiceResult to trigger processing
        }
    }, [isListening, status]);

    // Live update of transcript while listening
    useEffect(() => {
        if (isListening) {
            setDebugTranscript(transcript);
        }
    }, [transcript, isListening]);



    const handleOrbClick = () => {
        if (status === 'idle' || status === 'speaking') {
            setCurrentIntent(null); // Clear previous
            startListening();
        } else if (status === 'listening') {
            stopListening();
        }
    };

    return (
        <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', width: '100%', maxWidth: '600px', zIndex: 10 }}>
            <NeuralMesh />
            {/* Debug/Transcript Overlay */}
            <div style={{ position: 'fixed', top: 20, left: 0, right: 0, textAlign: 'center', opacity: 0.6, pointerEvents: 'none' }}>
                <p style={{ fontSize: '0.9rem', letterSpacing: '1px' }}>{debugTranscript || "Waiting for intent..."}</p>
            </div>

            {/* Main Orb Interaction */}
            <div onClick={handleOrbClick} style={{ cursor: 'pointer', marginBottom: '20px' }}>
                <Orb state={status} />
            </div>

            <div style={{ textAlign: 'center', minHeight: '30px', color: 'var(--text-secondary)' }}>
                {status === 'idle' && "Tap Orb to speak"}
                {status === 'listening' && "Listening..."}
                {status === 'processing' && "Thinking..."}
                {status === 'speaking' && "Answering..."}
            </div>

            {/* Dynamic UI */}
            <GenerativeCanvas intent={currentIntent} threads={threads} />
        </div>
    );
};

export default VoiceShell;
