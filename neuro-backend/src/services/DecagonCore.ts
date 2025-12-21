import { EventEmitter } from 'events';
import { prisma } from '../app';

export enum EngineType {
    OVERLORD = 'OVERLORD',
    GAMER = 'GAMER',
    SOCIALITE = 'SOCIALITE',
    RESEARCHER = 'RESEARCHER',
    CODER = 'CODER',
    DJ = 'DJ',
    HAWK = 'HAWK',
    VAULT = 'VAULT',
    BROKER = 'BROKER',
    ARCHITECT = 'ARCHITECT'
}

class DecagonCore extends EventEmitter {
    private engines: Map<EngineType, any> = new Map();

    constructor() {
        super();
        this.initializeEngines();
    }

    private initializeEngines() {
        console.log('🔟 Initializing Decagon Hive Mind...');
        Object.values(EngineType).forEach(type => {
            this.engines.set(type, { status: 'ONLINE', load: 0 });
            this.logSystemEvent(type, 'Engine Initialized');
        });
    }

    private async logSystemEvent(source: string, message: string) {
        try {
            // Persist to DB if available
            await prisma.systemLog.create({
                data: {
                    level: 'INFO',
                    source: source,
                    message: message
                }
            });
        } catch (error) {
            console.log(`[${source}] ${message} (DB persistence failed)`);
        }
    }

    public async processIntent(userInput: string) {
        // Simple routing logic - to be expanded
        const lower = userInput.toLowerCase();
        let targetEngine = EngineType.OVERLORD;

        if (lower.includes('play')) targetEngine = EngineType.GAMER;
        if (lower.includes('research') || lower.includes('find')) targetEngine = EngineType.RESEARCHER;

        await this.logSystemEvent('DecagonCore', `Processing intent: ${userInput} -> ${targetEngine}`);

        return {
            success: true,
            engine: targetEngine,
            response: `Routed '${userInput}' to ${targetEngine} for processing.`
        };
    }

    public getStatus() {
        return Array.from(this.engines.entries()).map(([type, data]) => ({ type, ...data }));
    }
}

export const decagon = new DecagonCore();
