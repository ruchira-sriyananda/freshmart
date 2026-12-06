# FreshMart CLI System (K2636550)

> **Enterprise-Grade CLI Grocery Management & Shopping System** implemented in Java, featuring ANSI color-enhanced terminal UI/UX, SQLite database persistence, and robust design patterns architecture.

---

## 📑 Table of Contents
1. [System Prerequisites](#-system-prerequisites)
2. [Installation & Setup Guide](#-installation--setup-guide)
3. [Application User Guide & Walkthrough](#-application-user-guide--walkthrough)
4. [System Login Credentials](#-system-login-credentials)

---

## ⚙️ System Prerequisites
- **Java Development Kit (JDK):** Version 17 (LTS) or 21
- **Apache Ant:** Version 1.10.14+
- **Git:** Version 2.x+

---

## 📦 Installation & Setup Guide

### Step 1: Install Prerequisites via Terminal

Open **PowerShell** and run the following commands:

1. **Install Java JDK 17:**
   ```cmd
   winget install EclipseAdoptium.Temurin.17.JDK
   ```

2. **Install Git:**
   ```cmd
   winget install Git.Git
   ```

3. **Install Apache Ant Automatically (Run in PowerShell):**
   ```powershell
   cd C:\Projects\FreshMart  # (Or navigate to your preferred installation folder path)
   Invoke-WebRequest -Uri 'https://archive.apache.org/dist/ant/binaries/apache-ant-1.10.14-bin.zip' -OutFile 'ant.zip'
   Expand-Archive -Path 'ant.zip' -DestinationPath 'C:\'
   Rename-Item 'C:\apache-ant-1.10.14' 'C:\ant'
   Remove-Item 'ant.zip'
   [Environment]::SetEnvironmentVariable('ANT_HOME', 'C:\ant', 'User')
   $userPath = [Environment]::GetEnvironmentVariable('Path', 'User')
   if ($userPath -notlike '*C:\ant\bin*') { [Environment]::SetEnvironmentVariable('Path', "$userPath;C:\ant\bin", 'User') }
   ```

4. **Restart your PowerShell terminal and verify installation:**
   ```cmd
   java -version
   git --version
   ant -version
   ```

### Step 2: Clone Repository & Run Application
1. Clone the repository:
   ```cmd
   git clone https://github.com/RuchiraSriyananda/freshmart.git
   cd FreshMart
   ```
2. **Run the Application:**

   > [!TIP]
   > 🚀 **Super Easy Way to Run:** Just **double-click the `run.bat` file** inside your `FreshMart` folder! It automatically compiles and launches the application instantly with a clean terminal interface.

---

## 🔑 System Login Credentials
- **Administrator:** Username: `admin`, Password: `admin123`
- **Customer Accounts:**
  - Username: `saman`, Password: `saman123`
  - Username: `nimal`, Password: `nimal123`
  - Username: `priya`, Password: `priya123`
