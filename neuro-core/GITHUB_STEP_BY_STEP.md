# Complete Guide: Push to GitHub & Download APK

## 📋 **What You'll Need**
- A computer with internet
- 15 minutes of time
- That's it!

---

## 🎯 **STEP-BY-STEP GUIDE**

### **PART 1: Install Git (One-Time Setup)**

#### Step 1.1: Download Git
1. Open your web browser
2. Go to: **https://git-scm.com/download/win**
3. Click the big blue "Download" button
4. Wait for download to complete (about 50MB)

#### Step 1.2: Install Git
1. Find the downloaded file (usually in Downloads folder)
2. Double-click `Git-2.xx.x-64-bit.exe`
3. Click "Next" on every screen (use default settings)
4. Click "Install"
5. Click "Finish" when done

#### Step 1.3: Verify Git is Installed
1. Press `Windows Key + R`
2. Type: `cmd`
3. Press Enter
4. Type: `git --version`
5. You should see: `git version 2.xx.x`

✅ **Git is now installed!**

---

### **PART 2: Create GitHub Account**

#### Step 2.1: Sign Up
1. Go to: **https://github.com/signup**
2. Enter your email address
3. Click "Continue"
4. Create a password
5. Choose a username (e.g., "yourname-dev")
6. Solve the puzzle (to prove you're human)
7. Click "Create account"

#### Step 2.2: Verify Email
1. Check your email inbox
2. Find email from GitHub
3. Click the verification link
4. You'll be redirected to GitHub

✅ **GitHub account created!**

---

### **PART 3: Create Repository on GitHub**

#### Step 3.1: Create New Repository
1. Log in to GitHub
2. Click the **"+"** button (top right corner)
3. Click **"New repository"**

#### Step 3.2: Fill Repository Details
1. **Repository name**: Type `neuro-core`
2. **Description**: Type `NeuroCore - AI-Native Mobile OS`
3. **Public/Private**: Choose "Public" (so GitHub Actions works for free)
4. **DO NOT** check "Add a README file"
5. **DO NOT** check "Add .gitignore"
6. **DO NOT** choose a license
7. Click **"Create repository"**

#### Step 3.3: Copy Repository URL
1. You'll see a page with setup instructions
2. Find the section that says "…or push an existing repository from the command line"
3. You'll see a URL like: `https://github.com/YOUR_USERNAME/neuro-core.git`
4. **Keep this page open** - you'll need it!

✅ **Repository created!**

---

### **PART 4: Push Your Code to GitHub**

#### Step 4.1: Open PowerShell
1. Press `Windows Key`
2. Type: `PowerShell`
3. Click "Windows PowerShell"

#### Step 4.2: Navigate to Your Project
```powershell
cd c:\Users\gadap\Downloads\AI\neuro-core
```
Press Enter

#### Step 4.3: Initialize Git
```powershell
git init
```
Press Enter

You should see: `Initialized empty Git repository`

#### Step 4.4: Add All Files
```powershell
git add .
```
Press Enter

(The dot means "add everything")

#### Step 4.5: Create First Commit
```powershell
git commit -m "Initial commit - NeuroCore v1.0"
```
Press Enter

You should see a list of files being committed

#### Step 4.6: Rename Branch to Main
```powershell
git branch -M main
```
Press Enter

#### Step 4.7: Connect to GitHub
Replace `YOUR_USERNAME` with your actual GitHub username:

```powershell
git remote add origin https://github.com/YOUR_USERNAME/neuro-core.git
```
Press Enter

**Example**: If your username is "john-dev", type:
```powershell
git remote add origin https://github.com/john-dev/neuro-core.git
```

#### Step 4.8: Push to GitHub
```powershell
git push -u origin main
```
Press Enter

**You'll be asked for credentials:**
1. **Username**: Type your GitHub username
2. **Password**: **DO NOT** type your password!
   - Instead, you need a "Personal Access Token"
   - Follow Step 4.9 below

#### Step 4.9: Create Personal Access Token (PAT)
1. Go to: **https://github.com/settings/tokens**
2. Click **"Generate new token"** → **"Generate new token (classic)"**
3. **Note**: Type "NeuroCore Build"
4. **Expiration**: Choose "No expiration"
5. **Scopes**: Check these boxes:
   - ✅ `repo` (all sub-boxes)
   - ✅ `workflow`
6. Scroll down and click **"Generate token"**
7. **IMPORTANT**: Copy the token (starts with `ghp_...`)
8. **Save it somewhere safe** - you won't see it again!

#### Step 4.10: Push Again with Token
```powershell
git push -u origin main
```

When asked for password, **paste your token** (not your password!)

You should see:
```
Enumerating objects: 100, done.
Counting objects: 100% (100/100), done.
...
To https://github.com/YOUR_USERNAME/neuro-core.git
 * [new branch]      main -> main
```

✅ **Code is now on GitHub!**

---

### **PART 5: Wait for GitHub to Build APK**

#### Step 5.1: Go to Actions Tab
1. Go to your repository: `https://github.com/YOUR_USERNAME/neuro-core`
2. Click the **"Actions"** tab (top menu)

#### Step 5.2: Watch the Build
1. You'll see a workflow running: "Build APK"
2. It will show a yellow dot 🟡 (building)
3. Wait 3-5 minutes
4. It will turn green ✅ (success) or red ❌ (failed)

#### Step 5.3: If Build Fails
If you see a red ❌, click on it and tell me the error message. I'll help you fix it.

#### Step 5.4: If Build Succeeds
You'll see a green checkmark ✅

---

### **PART 6: Download Your APK**

#### Step 6.1: Click on the Successful Build
1. Click on the green checkmark workflow
2. You'll see the build details

#### Step 6.2: Download Artifact
1. Scroll down to **"Artifacts"** section
2. You'll see: **"app-debug"**
3. Click on it to download
4. A ZIP file will download (about 5-10 MB)

#### Step 6.3: Extract APK
1. Find the downloaded ZIP file (usually in Downloads folder)
2. Right-click → "Extract All"
3. Click "Extract"
4. Open the extracted folder
5. You'll find: **`app-debug.apk`**

✅ **YOU HAVE YOUR APK!**

---

### **PART 7: Install APK on Your Phone**

#### Step 7.1: Transfer to Phone
**Option A: USB Cable**
1. Connect phone to computer with USB cable
2. Copy `app-debug.apk` to phone's Download folder

**Option B: Email**
1. Email the APK to yourself
2. Open email on phone
3. Download the attachment

**Option C: Cloud Storage**
1. Upload to Google Drive / Dropbox
2. Download on phone

#### Step 7.2: Install on Phone
1. Open the APK file on your phone
2. You'll see: "Install blocked"
3. Tap "Settings"
4. Enable "Install unknown apps" or "Unknown sources"
5. Go back and tap "Install"
6. Wait for installation
7. Tap "Open"

✅ **NeuroCore is now installed on your phone!**

---

## 🎉 **CONGRATULATIONS!**

You've successfully:
- ✅ Installed Git
- ✅ Created GitHub account
- ✅ Pushed code to GitHub
- ✅ Built APK automatically
- ✅ Downloaded APK
- ✅ Installed on phone

---

## 🆘 **Troubleshooting**

### Problem: "git: command not found"
**Solution**: Restart PowerShell after installing Git

### Problem: "Permission denied"
**Solution**: Use Personal Access Token, not password

### Problem: "Build failed" on GitHub
**Solution**: Tell me the error message, I'll fix it

### Problem: "Can't install APK"
**Solution**: 
1. Go to Settings → Security
2. Enable "Unknown sources"
3. Try again

---

## 📞 **Need Help?**

If you get stuck at any step:
1. Take a screenshot of the error
2. Tell me which step number you're on
3. I'll help you fix it immediately!

---

**Ready to start? Begin with PART 1!**
