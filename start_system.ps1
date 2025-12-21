$host.ui.RawUI.WindowTitle = "NEURO-OS LAUNCHER"
Write-Host "🚀 INITIALIZING NEURO-OS ENTERPRISE SYSTEM..." -ForegroundColor Cyan

# Start Backend
Write-Host "🧠 Starting Cortex (Backend)..." -ForegroundColor Yellow
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd neuro-backend; npm run dev"

# Start Frontend
Write-Host "🖥️  Starting Interface (Frontend)..." -ForegroundColor Green
Start-Process powershell -ArgumentList "-NoExit", "-Command", "cd neuro-os; npm run dev"

Write-Host "✅ SYSTEM ACTIVE. Access UI at http://localhost:5173" -ForegroundColor Cyan
