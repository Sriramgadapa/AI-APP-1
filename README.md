# AI2 - Unified AI Operating System

## Overview

This is the unified AI Operating System combining all components from:
- **AI/neuro-core** (OMNI-PRIME) - Advanced Android OS with 10 AI engines
- **AI/neuro-os** - React/Vite web frontend
- **OS/NeuroCore** - Complete automation implementation

---

## Project Structure

```
AI2/
├── neuro-core/              # Main Android application (unified)
│   ├── app/                 # Android app with all features
│   ├── UNIFIED_ARCHITECTURE.md
│   └── SYNCHRONIZATION_SUMMARY.md
│
├── neuro-os/                # Web frontend for remote control
│   ├── src/                 # React components
│   └── package.json
│
└── NeuroCore-Original/      # Original OS/NeuroCore (reference)
    └── app/                 # Original automation code
```

---

## Main Project: neuro-core

The primary unified Android application with:

### Core Features
- ✅ 10 Decagon AI engines (Overlord, Gamer, Socialite, Researcher, Coder, DJ, Hawk, Vault, Broker, Architect)
- ✅ Complete automation (ClickDispatcher, LogicParser, ThreadManager)
- ✅ Military-grade security (AES-256-GCM encryption)
- ✅ Context engine with vector database
- ✅ Shadow Realms (10 virtual displays)
- ✅ Genesis cycle (24-hour learning)
- ✅ MCP integration

### Build & Deploy

```bash
cd AI2/neuro-core
./gradlew clean build
./gradlew assembleDebug
```

---

## Web Frontend: neuro-os

React/Vite web interface for remote control:

```bash
cd AI2/neuro-os
npm install
npm run dev
```

---

## Quick Start

1. **Build Android App**:
   ```bash
   cd c:/Users/gadap/Downloads/AI2/neuro-core
   ./gradlew assembleDebug
   ```

2. **Install APK** on Android device

3. **Enable Permissions**:
   - Accessibility Service
   - Display Over Other Apps
   - All required permissions

4. **Test Commands**:
   - `"shadow whatsapp"` - Run WhatsApp in background
   - `"Play Spotify and text Sarah I'm late"` - Multi-app automation

---

## Documentation

- [Unified Architecture](neuro-core/UNIFIED_ARCHITECTURE.md) - Complete system design
- [Synchronization Summary](neuro-core/SYNCHRONIZATION_SUMMARY.md) - What was merged

---

**Version**: Unified v1.0  
**Created**: 2025-12-17  
**Location**: `c:/Users/gadap/Downloads/AI2`
