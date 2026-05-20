const express = require('express');
const http = require('http');
const WebSocket = require('ws');
const cors = require('cors');
const path = require('path');
const fs = require('fs');
const { spawn } = require('child_process');
const si = require('systeminformation');

const app = express();
app.use(cors());
app.use(express.json());

const PORT = process.env.PORT || 3000;
const WORKSPACE_DIR = path.resolve(__dirname, '..');

let agentStatus = {
  state: 'Idle', // 'Idle', 'Thinking', 'Coding', 'Running Tests', 'Error'
  lastActive: new Date().toISOString(),
  currentTask: 'Waiting for remote commands...'
};

// --- Google Antigravity Session Telemetry Helper ---

const getActiveBrainDir = () => {
  const brainDir = '/Users/imachome/.gemini/antigravity/brain';
  if (!fs.existsSync(brainDir)) return null;
  
  try {
    const dirs = fs.readdirSync(brainDir);
    let latestDir = null;
    let latestTime = 0;

    for (const dir of dirs) {
      const fullPath = path.join(brainDir, dir);
      if (!fs.statSync(fullPath).isDirectory()) continue;

      const logFile = path.join(fullPath, '.system_generated/logs/transcript.jsonl');
      if (fs.existsSync(logFile)) {
        const mtime = fs.statSync(logFile).mtimeMs;
        if (mtime > latestTime) {
          latestTime = mtime;
          latestDir = fullPath;
        }
      }
    }
    return latestDir;
  } catch (err) {
    console.error('Error finding active brain dir:', err);
    return null;
  }
};

// --- REST Endpoints ---

// 1. Status & Metrics
app.get('/api/status', async (req, res) => {
  try {
    const cpu = await si.currentLoad();
    const mem = await si.mem();
    const disk = await si.fsSize();
    
    // Pick the primary disk
    const mainDisk = disk[0] || { use: 0, size: 0, used: 0 };

    res.json({
      agent: agentStatus,
      system: {
        cpuUsage: Math.round(cpu.currentLoad),
        ramUsage: Math.round((mem.active / mem.total) * 100),
        ramUsedGB: (mem.active / (1024 * 1024 * 1024)).toFixed(1),
        ramTotalGB: (mem.total / (1024 * 1024 * 1024)).toFixed(1),
        diskUsage: Math.round(mainDisk.use),
        diskUsedGB: (mainDisk.used / (1024 * 1024 * 1024)).toFixed(1),
        diskTotalGB: (mainDisk.size / (1024 * 1024 * 1024)).toFixed(1),
        os: process.platform,
        uptime: Math.round(process.uptime())
      }
    });
  } catch (err) {
    res.status(500).json({ error: 'Failed to fetch metrics', details: err.message });
  }
});

// 2. Control Actions
app.post('/api/control', (req, res) => {
  const { action, value } = req.body;
  
  if (action === 'set_status') {
    agentStatus.state = value.state || 'Idle';
    agentStatus.currentTask = value.currentTask || 'None';
    agentStatus.lastActive = new Date().toISOString();
    return res.json({ success: true, agent: agentStatus });
  }

  if (action === 'shutdown') {
    res.json({ success: true, message: 'Shutting down bridge server...' });
    setTimeout(() => process.exit(0), 1000);
    return;
  }

  res.status(400).json({ error: 'Invalid action' });
});

// 3. File Explorer: List files
app.get('/api/files', (req, res) => {
  const relPath = req.query.path || '';
  const targetDir = path.resolve(WORKSPACE_DIR, relPath);

  // Security: prevent directory traversal outside workspace
  if (!targetDir.startsWith(WORKSPACE_DIR)) {
    return res.status(403).json({ error: 'Access denied' });
  }

  try {
    if (!fs.existsSync(targetDir)) {
      return res.status(404).json({ error: 'Directory not found' });
    }

    const items = fs.readdirSync(targetDir).map(file => {
      const fullPath = path.join(targetDir, file);
      const stats = fs.statSync(fullPath);
      return {
        name: file,
        path: path.relative(WORKSPACE_DIR, fullPath),
        isDirectory: stats.isDirectory(),
        size: stats.size,
        modifiedAt: stats.mtime
      };
    });

    res.json({
      currentPath: relPath,
      items: items.sort((a, b) => b.isDirectory - a.isDirectory || a.name.localeCompare(b.name))
    });
  } catch (err) {
    res.status(500).json({ error: 'Failed to read directory', details: err.message });
  }
});

// 4. File Explorer: Read file
app.post('/api/files/read', (req, res) => {
  const { filePath } = req.body;
  const targetFile = path.resolve(WORKSPACE_DIR, filePath);

  if (!targetFile.startsWith(WORKSPACE_DIR)) {
    return res.status(403).json({ error: 'Access denied' });
  }

  try {
    if (!fs.existsSync(targetFile) || fs.statSync(targetFile).isDirectory()) {
      return res.status(404).json({ error: 'File not found' });
    }

    const content = fs.readFileSync(targetFile, 'utf8');
    res.json({ filePath, content });
  } catch (err) {
    res.status(500).json({ error: 'Failed to read file', details: err.message });
  }
});

// 5. File Explorer: Write file
app.post('/api/files/write', (req, res) => {
  const { filePath, content } = req.body;
  const targetFile = path.resolve(WORKSPACE_DIR, filePath);

  if (!targetFile.startsWith(WORKSPACE_DIR)) {
    return res.status(403).json({ error: 'Access denied' });
  }

  try {
    const parentDir = path.dirname(targetFile);
    if (!fs.existsSync(parentDir)) {
      fs.mkdirSync(parentDir, { recursive: true });
    }

    fs.writeFileSync(targetFile, content, 'utf8');
    res.json({ success: true, message: 'File written successfully' });
  } catch (err) {
    res.status(500).json({ error: 'Failed to write file', details: err.message });
  }
});

// --- Google Antigravity Session Endpoints ---

// 6. Live Chat Telemetry (parses transcript.jsonl)
app.get('/api/antigravity/chat', (req, res) => {
  const activeDir = getActiveBrainDir();
  if (!activeDir) {
    return res.status(404).json({ error: 'No active Google Antigravity session found.' });
  }

  const logPath = path.join(activeDir, '.system_generated/logs/transcript.jsonl');
  if (!fs.existsSync(logPath)) {
    return res.status(404).json({ error: 'Conversation log file not found.' });
  }

  try {
    const content = fs.readFileSync(logPath, 'utf8');
    const lines = content.split('\n');
    const messages = [];

    for (const line of lines) {
      if (!line.trim()) continue;
      try {
        const step = JSON.parse(line);
        // Map user input and planner response blocks to distinctive roles
        if (step.type === 'USER_INPUT') {
          messages.push({
            sender: 'User',
            text: step.content || '',
            timestamp: step.timestamp || new Date().toISOString()
          });
        } else if (step.type === 'PLANNER_RESPONSE' || (step.source === 'MODEL' && step.content && step.type === 'OUTGOING_MESSAGE')) {
          messages.push({
            sender: 'Antigravity AI',
            text: step.content || '',
            timestamp: step.timestamp || new Date().toISOString()
          });
        } else if (step.source === 'MODEL' && step.content && !step.tool_calls) {
          // General model messages (if any)
          messages.push({
            sender: 'Antigravity AI',
            text: step.content || '',
            timestamp: step.timestamp || new Date().toISOString()
          });
        }
      } catch (e) {
        // Skip malformed lines
      }
    }

    res.json({ messages });
  } catch (err) {
    res.status(500).json({ error: 'Failed to parse conversation log', details: err.message });
  }
});

// 6.5. Send Message (appends to transcript.jsonl)
app.post('/api/antigravity/chat', (req, res) => {
  const { message } = req.body;
  if (!message || !message.trim()) {
    return res.status(400).json({ error: 'Message cannot be empty.' });
  }

  const activeDir = getActiveBrainDir();
  if (!activeDir) {
    return res.status(404).json({ error: 'No active Google Antigravity session found.' });
  }

  const logPath = path.join(activeDir, '.system_generated/logs/transcript.jsonl');
  if (!fs.existsSync(logPath)) {
    return res.status(404).json({ error: 'Conversation log file not found.' });
  }

  try {
    const content = fs.readFileSync(logPath, 'utf8');
    const lines = content.split('\n').filter(line => line.trim());
    let nextStepIndex = 0;

    if (lines.length > 0) {
      try {
        const lastStep = JSON.parse(lines[lines.length - 1]);
        if (lastStep && typeof lastStep.step_index === 'number') {
          nextStepIndex = lastStep.step_index + 1;
        } else {
          nextStepIndex = lines.length;
        }
      } catch (e) {
        nextStepIndex = lines.length;
      }
    }

    const newStep = {
      step_index: nextStepIndex,
      source: 'USER_EXPLICIT',
      type: 'USER_INPUT',
      status: 'DONE',
      created_at: new Date().toISOString(),
      content: `<USER_REQUEST>\n${message}\n</USER_REQUEST>`
    };

    fs.appendFileSync(logPath, '\n' + JSON.stringify(newStep) + '\n', 'utf8');
    res.json({ success: true, message: 'Message logged successfully', step: newStep });
  } catch (err) {
    res.status(500).json({ error: 'Failed to append user message', details: err.message });
  }
});

// 7. Dynamic Tasks Tracker (parses task.md)
app.get('/api/antigravity/tasks', (req, res) => {
  const activeDir = getActiveBrainDir();
  if (!activeDir) {
    return res.status(404).json({ error: 'No active Google Antigravity session found.' });
  }

  const taskPath = path.join(activeDir, 'task.md');
  if (!fs.existsSync(taskPath)) {
    return res.status(404).json({ error: 'Task checklist file not found.' });
  }

  try {
    const content = fs.readFileSync(taskPath, 'utf8');
    const lines = content.split('\n');
    const tasks = [];

    for (const line of lines) {
      const trimmed = line.trim();
      if (trimmed.startsWith('- [ ]')) {
        tasks.push({
          text: trimmed.replace('- [ ]', '').trim(),
          isCompleted: false,
          isInProgress: false
        });
      } else if (trimmed.startsWith('- [x]') || trimmed.startsWith('- [X]')) {
        tasks.push({
          text: trimmed.replace('- [x]', '').replace('- [X]', '').trim(),
          isCompleted: true,
          isInProgress: false
        });
      } else if (trimmed.startsWith('- [/]')) {
        tasks.push({
          text: trimmed.replace('- [/]', '').trim(),
          isCompleted: false,
          isInProgress: true
        });
      }
    }

    res.json({ tasks });
  } catch (err) {
    res.status(500).json({ error: 'Failed to parse task file', details: err.message });
  }
});

// --- Server & WebSocket Configuration ---

const server = http.createServer(app);
const wss = new WebSocket.Server({ server });

wss.on('connection', (ws, req) => {
  const url = new URL(req.url, `http://${req.headers.host}`);
  
  if (url.pathname === '/ws/terminal') {
    console.log('Client connected to WebSocket terminal');
    
    // Spawn active shell (zsh on mac, else sh)
    const shellType = process.platform === 'darwin' ? 'zsh' : 'sh';
    const shell = spawn(shellType, [], {
      cwd: WORKSPACE_DIR,
      env: { ...process.env, TERM: 'xterm-256color', PAGER: 'cat' }
    });

    ws.send(JSON.stringify({ type: 'output', data: `Connected to Antigravity Remote Shell (${shellType})\r\n$ ` }));

    shell.stdout.on('data', (data) => {
      ws.send(JSON.stringify({ type: 'output', data: data.toString() }));
    });

    shell.stderr.on('data', (data) => {
      ws.send(JSON.stringify({ type: 'output', data: data.toString() }));
    });

    shell.on('close', (code) => {
      ws.send(JSON.stringify({ type: 'output', data: `\r\nShell process exited with code ${code}\r\n` }));
      ws.close();
    });

    ws.on('message', (message) => {
      try {
        const payload = JSON.parse(message);
        if (payload.type === 'input') {
          shell.stdin.write(payload.data);
        }
      } catch (err) {
        // Fallback for raw text
        shell.stdin.write(message.toString() + '\n');
      }
    });

    ws.on('close', () => {
      console.log('Client disconnected from terminal WebSocket');
      shell.kill();
    });
  } else {
    ws.close();
  }
});

// Start Server
server.listen(PORT, '0.0.0.0', () => {
  console.log(`==================================================`);
  console.log(` Antigravity Bridge Server running on port ${PORT}`);
  console.log(` Access locally: http://localhost:${PORT}`);
  console.log(` Target workspace: ${WORKSPACE_DIR}`);
  console.log(`==================================================`);
});
