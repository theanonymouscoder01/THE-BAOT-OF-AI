# ⚡ AI Chatbot — Java Backend + Web Frontend

Powered by **Groq (Llama 3.1)** + **Serper Google Search**. Runs fully locally via VS Code.

---

## 📁 Project Structure

```
chatbot-vscode/
├── src/
│   ├── Main.java            ← HTTP server + entry point
│   └── ChatBotService.java  ← Groq API + Serper search logic
├── frontend/
│   └── index.html           ← Chat UI (opens in browser)
├── .vscode/
│   ├── tasks.json           ← Compile & Run tasks
│   └── launch.json          ← Debug config
└── README.md
```

---

## ✅ Prerequisites

| Tool | Version | Check |
|------|---------|-------|
| JDK  | 11+     | `java -version` |
| VS Code | Any | — |
| Extension | [Extension Pack for Java](https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack) | Install once |

---

## 🚀 How to Run

### Option A — Terminal (simplest)
```bash
# 1. Open this folder in VS Code, then open a terminal (Ctrl+`)

# 2. Compile
mkdir -p out
javac src/ChatBotService.java src/Main.java -d out

# 3. Run the server
java -cp out Main
```

### Option B — VS Code Tasks
Press `Ctrl+Shift+P` → **"Tasks: Run Task"** → **"2. Run Server"**  
(This auto-compiles then starts the server)

### Option C — VS Code Run & Debug
Press `F5` (uses `launch.json`)

---

## 🌐 Open the UI

Once the server is running, you'll see:
```
╔══════════════════════════════════════════╗
║   AI Chatbot Server running on port 8080  ║
║   Open: http://localhost:8080             ║
╚══════════════════════════════════════════╝
```

Open your browser and go to: **http://localhost:8080**

---

## 🔑 API Keys

Both keys are already set in `src/ChatBotService.java`.  
If they expire, replace them:

```java
private static final String GROQ_API_KEY   = "gsk_...";   // groq.com
private static final String SERPER_API_KEY = "...";        // serper.dev
```

## ☁️ Deploying to Railway

Railway (and many hosts) provides the port number via the `PORT`
environment variable; `Main.java` already reads this and defaults to 8080.  
A simple `Procfile` is included (make sure it's at the **repository root** or adjust the path if your sources are nested):

```
web: cd chatbot-vscode && javac -d out src/*.java && java -cp out Main
```

If you moved the project files up one level, use the simpler form above instead. The key is that Railway runs commands from the repo root, so paths must be correct.
API keys are loaded from environment variables if present. In the
Railway dashboard set:

```
GROQ_API_KEY=your_groq_key
SERPER_API_KEY=your_serper_key
```

The frontend uses a **relative fetch path** (`/chat`), so the same
code works locally and after deployment without modification.

> Visit `https://your-app.up.railway.app` once deployed.
>
> ⚠️ **Deployment gotcha:** if your repo has an extra top‑level folder (`chatbot-vscode/chatbot-vscode`), Railway may start the frontend without running the server. Either move the Java code and `Procfile` into the repository root or update the **Procfile** to `cd` into the inner directory as shown above.
>
| API returns 401 | Your Groq/Serper key expired — get a new one |
| Port 8080 in use | Change `int port = 8080` in `Main.java` to e.g. `9090` |

---

© 2026 Anjali Kumari. All rights reserved.
