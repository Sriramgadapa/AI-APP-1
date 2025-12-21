import express from 'express';
import cors from 'cors';
import { PrismaClient } from '@prisma/client';

export const prisma = new PrismaClient();
const app = express();

app.use(cors());
app.use(express.json());

// Health Check
app.get('/health', (req, res) => {
    res.json({ status: 'ok', timestamp: new Date() });
});

// Placeholder Logs Endpoint
app.get('/api/logs', async (req, res) => {
    try {
        const logs = await prisma.systemLog.findMany({
            orderBy: { timestamp: 'desc' },
            take: 50
        });
        res.json(logs);
    } catch (e) {
        res.status(500).json({ error: "Failed to fetch logs" });
    }
});

// Placeholder Engine Status
app.get('/api/status', async (req, res) => {
    try {
        const states = await prisma.engineState.findMany();
        res.json(states);
    } catch (e) {
        res.status(500).json({ error: "Failed to fetch status" });
    }
});

// Command Processing Endpoint
import { decagon } from './services/DecagonCore';
app.post('/api/command', async (req, res) => {
    try {
        const { command } = req.body;
        if (!command) return res.status(400).json({ error: "Command required" });

        const result = await decagon.processIntent(command);
        res.json(result);
    } catch (e) {
        res.status(500).json({ error: "Command processing failed" });
    }
});

export default app;
