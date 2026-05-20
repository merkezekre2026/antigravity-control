# 📱 Antigravity Remote Control Suite

[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-purple.svg?style=flat&logo=kotlin)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-blue.svg?style=flat&logo=android)](https://developer.android.com/jetpack/compose)
[![Node.js](https://img.shields.io/badge/Node.js-18%2B-green.svg?style=flat&logo=node.js)](https://nodejs.org)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

Antigravity Remote Control is a high-performance, modern remote management and monitoring suite designed for host systems (macOS/Linux) and active **Google Antigravity AI** assistant sessions. 

The suite comprises a native Android application built with **Kotlin & Jetpack Compose (Material 3)** and a lightweight **Node.js (Express & WebSockets)** Bridge Server running on the host machine.

---

## 🏗️ System Architecture

The mobile client (Android) communicates with the remote host via the Node.js Bridge Server over the local network using REST HTTP endpoints and WebSockets for real-time telemetry stream.

```mermaid
graph TD
    subgraph MobileDevice ["Mobile Device (Android)"]
        App[Antigravity Mobile App]
    end
    subgraph RemoteHost ["Remote Host (macOS/Linux)"]
        Server[Bridge Server: Port 3000]
        Workspace[Workspace Folder]
        OS[Terminal & System CPU/RAM]
        BrainDir["~/.gemini/antigravity/brain/<session_id>/"]
    end
    App -- HTTP REST --> Server
    App -- WebSockets (Interactive Shell) --> Server
    Server -- File Operations --> Workspace
    Server -- OS execution & Metrics --> OS
    Server -- Auto-Discovers & Parses --> BrainDir
    BrainDir -- logs/transcript.jsonl --> ChatLog[Live Chat Telemetry]
    BrainDir -- task.md --> TaskList[Agent Tasks Checklist]
```

---

## 🌟 Key Features

### 1. 🧠 Google Antigravity Session Telemetry & Messaging (AI Agent Tab)
* **Live Chat History**: Monitor full dialogues between the user and the AI assistant in real-time, rendered as styled chat bubbles (Electric Cyan for User, Cosmic Purple for the Antigravity Agent) with distinct avatars. Automatically scrolls to the latest message.
* **Live Message Injection (Send Message)**: Command the assistant directly from the mobile app. The Bridge Server parses `transcript.jsonl`, increments the active step index, appends the new `USER_INPUT` request, and enables the host AI session to instantly ingest your new instruction!
* **Dynamic Task Tracker**: Follow the active checklist parsed from host `task.md`. Completed items are marked with green checkmarks, active tasks pulse with neon cyan glows and feature an animated rotating reload icon, and pending tasks display as empty checkpoints.

### 📊 2. System Monitoring & Control (Dashboard)
* **Real-time Diagnostics**: Track CPU utilization, RAM usage, and primary disk storage using animated, glowing circular progress charts.
* **Remote Commands**: Manually override the assistant state (`Idle`, `Thinking`, `Coding`, `Running Tests`, `Error`) or remotely trigger a secure server shutdown.

### 🐚 3. Interactive WebSockets Remote Terminal
* Connect directly to the host's default shell (`zsh` or `sh`) over real-time WebSockets.
* Full-featured interactive terminal with monospace fonts that forwards mobile inputs (stdin) and streams console outputs (stdout/stderr) instantly.

### 📂 4. Workspace Explorer & Code Editor
* Browse the workspace directory tree structure on your mobile device.
* Open any text or source file inside a full-screen code editor dialog, modify code on your phone, and save changes back to the host machine instantly.

---

## 🚀 Quick Start

### 1. Start the Bridge Server

On your host machine, navigate to the `server` directory, install dependencies, and run:

```bash
cd server
npm install
npm start
```
*The server will boot and print the local network address (default port `3000`).*

### 2. Run the Android App

1. Open **Android Studio**.
2. Click **Open Project** and choose the `android` folder.
3. Wait for the Gradle sync to complete.
4. Connect a physical Android device (on the same Wi-Fi network) or launch an emulator, and run the app.
5. In the Connection Screen, enter your computer's local IP address (e.g. `192.168.1.2`) and port `3000`, then click **Connect**!

---

## 📂 Project Structure

```text
AG-Mobile/
├── android/               # Native Android Project using Jetpack Compose
│   ├── app/
│   │   ├── build.gradle.kts
│   │   └── src/main/java/com/antigravity/control/
│   │       ├── data/      # Data models and API response mappings
│   │       ├── network/   # OkHttp REST client and WebSocket listeners
│   │       └── ui/        # Material 3 UI screens (Dashboard, Chat, Terminal, etc.)
│   └── build.gradle.kts
├── server/                # Node.js Express & WebSocket Bridge Server
│   ├── index.js           # Core system metrics, terminal pty, and file APIs
│   └── package.json
└── .gitignore             # Global git exclusions list
```

---

## 🛠️ Technology Stack & Libraries

- **Android (Kotlin)**:
  - Jetpack Compose (Declarative UI)
  - Navigation Compose (Navigation graph)
  - OkHttp3 (Asynchronous HTTP and WebSockets)
  - Gson (JSON serialization)
- **Node.js (Backend)**:
  - Express.js (REST APIs)
  - ws (WebSockets layer)
  - systeminformation (Operating system diagnostics)

---

## 🔒 Security Note

Since the Bridge Server allows command execution and file system manipulation, it is strongly advised to run it only inside trusted local networks (Wi-Fi/VPN). The server includes directory traversal check mechanisms to prevent operations outside the project workspace.

---

## 📄 License

This project is licensed under the **MIT License**. See the [LICENSE](LICENSE) file for more details.
