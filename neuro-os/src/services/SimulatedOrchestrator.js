// Simulates the CentralOrchestrator.kt logic in JavaScript
class SimulatedOrchestrator {
    constructor(updateCallback) {
        this.threads = Array(10).fill({ id: 0, status: 'IDLE', task: null, progress: 0 });
        this.updateCallback = updateCallback;
    }

    start() {
        // High-frequency Simulation loop (50ms)
        setInterval(() => {
            this.tick();
        }, 50);
    }

    tick() {
        let changed = false;
        this.threads = this.threads.map((thread, index) => {
            if (thread.status === 'RUNNING') {
                changed = true;
                // Turbo Mode: Tasks complete in ~200-300ms
                const newProgress = thread.progress + (Math.random() * 20 + 15);
                if (newProgress >= 100) {
                    return { ...thread, status: 'COMPLETED', progress: 100 };
                }
                return { ...thread, progress: newProgress };
            }
            // Clear completed tasks faster (cleanup to free up threads)
            if (thread.status === 'COMPLETED' && Math.random() > 0.8) {
                changed = true;
                return { ...thread, status: 'IDLE', task: null, progress: 0 };
            }
            return thread;
        });

        if (changed && this.updateCallback) {
            this.updateCallback([...this.threads]);
        }
    }

    dispatchTask(taskName) {
        // Find idle thread
        const threadIndex = this.threads.findIndex(t => t.status === 'IDLE');
        if (threadIndex !== -1) {
            const newThreads = [...this.threads];
            newThreads[threadIndex] = {
                id: threadIndex,
                status: 'RUNNING',
                task: taskName,
                progress: 0
            };
            this.threads = newThreads;
            if (this.updateCallback) this.updateCallback([...this.threads]);
            return true;
        }
        return false;
    }

    dispatchParallel(tasks) {
        tasks.forEach(task => this.dispatchTask(task));
    }
}

export default SimulatedOrchestrator;
