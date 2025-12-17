# AI2 - Unified AI Operating System 🤖

[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)
[![Android](https://img.shields.io/badge/Android-26%2B-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-purple.svg)](https://kotlinlang.org)
[![React](https://img.shields.io/badge/React-19.2.0-blue.svg)](https://react.dev)

> **Advanced AI Operating System** combining 10 specialized AI engines with complete automation, military-grade security, and web-based remote control.

---

## 🌟 Features

### Core Capabilities
- 🧠 **10 Decagon AI Engines** - Specialized agents (Overlord, Gamer, Socialite, Researcher, Coder, DJ, Hawk, Vault, Broker, Architect)
- 🤖 **Complete Automation** - ClickDispatcher, LogicParser, ThreadManager for autonomous operations
- 🔒 **Military-Grade Security** - AES-256-GCM encryption, secure vault, network firewall
- 🎭 **Shadow Realms** - 10 virtual displays for parallel app execution
- 🌅 **Genesis Cycle** - 24-hour learning and data indexing
- 🔗 **MCP Integration** - Model Context Protocol support
- 🌐 **Web Remote Control** - React/Vite frontend for remote management

---

## 📁 Project Structure

```
AI2/
├── neuro-core/              # 🤖 Main Android Application
│   ├── app/src/main/java/com/neurocore/
│   │   ├── ai/              # AI engines & Gemini client
│   │   ├── automation/      # Automation framework
│   │   ├── decagon/         # Decagon system core
│   │   ├── security/        # Security kernel & firewall
│   │   ├── services/        # Background services
│   │   └── hypervisor/      # Shadow Realm manager
│   ├── build.gradle.kts
│   └── settings.gradle.kts
│
├── neuro-os/                # 🌐 Web Frontend (React/Vite)
│   ├── src/
│   │   ├── components/      # React components
│   │   ├── services/        # API services
│   │   └── hooks/           # Custom hooks
│   ├── package.json
│   └── vite.config.js
│
└── NeuroCore-Original/      # 📚 Reference Implementation
```

---

## 🚀 Quick Start

### Prerequisites
- **Android Studio** (for Android app)
- **Android SDK 26+**
- **Node.js 18+** (for web frontend)
- **Gemini API Key** ([Get it here](https://makersuite.google.com/app/apikey))

### 1️⃣ Clone Repository
```bash
git clone https://github.com/Sriramgadapa/AI-APP-1.git
cd AI-APP-1
```

### 2️⃣ Setup Gemini API Key

#### For Android App
```bash
cd neuro-core

# Copy template file
cp local.properties.template local.properties

# Edit local.properties and add your API key:
# GEMINI_API_KEY=your_actual_gemini_api_key_here
```

#### For Web Frontend
```bash
cd neuro-os

# Copy template file
cp .env.template .env

# Edit .env and add your API key:
# VITE_GEMINI_API_KEY=your_actual_gemini_api_key_here
```

### 3️⃣ Build Android App
```bash
cd neuro-core

# Clean build
./gradlew clean

# Build debug APK
./gradlew assembleDebug

# APK location: app/build/outputs/apk/debug/app-debug.apk
```

### 4️⃣ Run Web Frontend
```bash
cd neuro-os

# Install dependencies
npm install

# Start development server
npm run dev

# Open browser to: http://localhost:5173
```

---

## 📱 Android App Installation

1. **Transfer APK** to your Android device
2. **Enable** "Install from Unknown Sources" in Settings
3. **Install** the APK
4. **Grant Permissions**:
   - ✅ Accessibility Service
   - ✅ Display Over Other Apps
   - ✅ Storage Access
   - ✅ Network Access

---

## 🎯 Usage Examples

### Voice Commands
```
"Shadow WhatsApp"              # Run WhatsApp in background
"Play Spotify and text Sarah"  # Multi-app automation
"Research quantum computing"    # AI research task
"Secure my passwords"          # Activate vault
```

### Web Interface
- **Dashboard**: Monitor all AI engines
- **Remote Control**: Execute commands remotely
- **Analytics**: View system performance
- **Settings**: Configure AI behavior

---

## 🏗️ Architecture

### Android App (neuro-core)
- **Language**: Kotlin
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 34 (Android 14)
- **Build System**: Gradle 8.3.1
- **UI Framework**: Jetpack Compose + Material3

### Web Frontend (neuro-os)
- **Framework**: React 19.2.0
- **Build Tool**: Vite 7.2.4
- **Styling**: CSS + Framer Motion
- **Icons**: Lucide React
- **Mobile**: Capacitor 7.4.4

---

## 🔐 Security Features

- **AES-256-GCM Encryption** - Military-grade data protection
- **Secure Vault** - Password and credential management
- **Network Firewall** - Traffic monitoring and filtering
- **Permission Management** - Granular access control
- **Secure Communication** - End-to-end encrypted messaging

---

## 📚 Documentation

- [📖 Unified Architecture](neuro-core/UNIFIED_ARCHITECTURE.md) - Complete system design
- [🔄 Synchronization Summary](neuro-core/SYNCHRONIZATION_SUMMARY.md) - Merge details
- [🔒 Security Architecture](neuro-core/SECURITY_ARCHITECTURE.md) - Security design
- [🛠️ Build Guide](neuro-core/BUILD_APK.md) - Detailed build instructions
- [🐙 GitHub Guide](neuro-core/GITHUB_STEP_BY_STEP.md) - Git workflow

---

## 🛠️ Development

### Build Commands

#### Android
```bash
# Debug build
./gradlew assembleDebug

# Release build (requires signing)
./gradlew assembleRelease

# Run tests
./gradlew test

# Clean build
./gradlew clean build
```

#### Web Frontend
```bash
# Development server
npm run dev

# Production build
npm run build

# Preview production build
npm run preview

# Lint code
npm run lint
```

---

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 📋 Requirements

### Android App
- Android 8.0 (API 26) or higher
- 2GB RAM minimum
- 500MB storage space
- Internet connection for AI features

### Web Frontend
- Modern browser (Chrome, Firefox, Safari, Edge)
- JavaScript enabled
- Internet connection

---

## 🐛 Troubleshooting

### Build Fails - Android
**Problem**: Gradle build fails  
**Solution**: Ensure `local.properties` contains correct SDK path and Gemini API key

### Build Fails - Web
**Problem**: npm install fails  
**Solution**: Use Node.js v18+ and run `npm install --legacy-peer-deps`

### API Key Not Working
**Problem**: Gemini API returns 401  
**Solution**: Verify API key is valid at https://makersuite.google.com/app/apikey

### App Crashes on Launch
**Problem**: App crashes immediately  
**Solution**: Check all required permissions are granted in Settings

---

## 📊 Project Statistics

- **Total Files**: 10,395
- **Languages**: Kotlin (45%), JavaScript (32%), TypeScript (12%), CSS (8%)
- **Lines of Code**: ~50,000+
- **AI Engines**: 10 specialized agents
- **Supported Platforms**: Android, Web

---

## 🗺️ Roadmap

- [ ] iOS app support
- [ ] Desktop application (Electron)
- [ ] Cloud synchronization
- [ ] Multi-device support
- [ ] Plugin system
- [ ] Voice assistant integration
- [ ] Advanced analytics dashboard

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 👥 Authors

- **AI2 Development Team** - Initial work

---

## 🙏 Acknowledgments

- Google Gemini AI for powerful AI capabilities
- Android development community
- React and Vite teams
- All contributors and testers

---

## 📞 Support

- **Issues**: [GitHub Issues](https://github.com/Sriramgadapa/AI-APP-1/issues)
- **Discussions**: [GitHub Discussions](https://github.com/Sriramgadapa/AI-APP-1/discussions)

---

## ⭐ Star History

If you find this project useful, please consider giving it a star! ⭐

---

**Version**: 1.0.0  
**Last Updated**: 2025-12-17  
**Status**: ✅ Active Development
