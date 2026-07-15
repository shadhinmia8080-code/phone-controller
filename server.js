import express from 'express';
import { createServer } from 'http';
import { Server } from 'socket.io';
import cors from 'cors';
import { v4 as uuidv4 } from 'uuid';

const app = express();
const server = createServer(app);
const io = new Server(server, {
  cors: {
    origin: "*",
    methods: ["GET", "POST"]
  }
});

app.use(cors());
app.use(express.json());
app.use(express.static('public'));

// Store connected devices
const connectedDevices = new Map();

// API Routes
app.get('/', (req, res) => {
  res.sendFile('public/index.html');
});

app.get('/api/devices', (req, res) => {
  const devices = Array.from(connectedDevices.values()).map(device => ({
    id: device.id,
    name: device.name,
    type: device.type,
    socketId: device.socketId,
    lastSeen: device.lastSeen,
    status: 'connected'
  }));
  res.json(devices);
});

app.get('/api/info', (req, res) => {
  res.json({
    server: 'Phone Controller Server',
    version: '1.0.0',
    connectedDevices: connectedDevices.size,
    timestamp: new Date().toISOString()
  });
});

// Socket.IO Events
io.on('connection', (socket) => {
  console.log('✓ New connection:', socket.id);

  // Android Device Registration
  socket.on('register-device', (data) => {
    const deviceId = uuidv4();
    const deviceData = {
      id: deviceId,
      socketId: socket.id,
      name: data.name || 'Android Device',
      type: 'android',
      lastSeen: new Date().toLocaleTimeString(),
      socket: socket,
      connectedAt: new Date().toISOString()
    };
    
    connectedDevices.set(socket.id, deviceData);
    console.log('✓ Device registered:', deviceId, data.name);
    
    // Broadcast to all clients
    io.emit('devices-updated', {
      devices: Array.from(connectedDevices.values()).map(d => ({
        id: d.id,
        name: d.name,
        type: d.type,
        socketId: d.socketId,
        status: 'connected',
        connectedAt: d.connectedAt
      }))
    });

    socket.emit('device-registered', {
      deviceId: deviceId,
      message: 'Device successfully registered',
      timestamp: new Date().toISOString()
    });
  });

  // Screenshot Update
  socket.on('screenshot', (imageData) => {
    const device = connectedDevices.get(socket.id);
    if (device) {
      io.emit('screenshot-update', {
        deviceId: device.id,
        image: imageData,
        timestamp: new Date().toLocaleTimeString()
      });
    }
  });

  // Screen Share Data
  socket.on('screen-data', (data) => {
    const device = connectedDevices.get(socket.id);
    if (device) {
      io.emit('screen-update', {
        deviceId: device.id,
        data: data
      });
    }
  });

  // Execute Control Command
  socket.on('execute-command', (data) => {
    const targetDevice = connectedDevices.get(data.socketId);
    if (targetDevice) {
      console.log('→ Command sent:', data.action, 'to device:', targetDevice.name);
      targetDevice.socket.emit('execute-command', {
        action: data.action,
        x: data.x,
        y: data.y,
        key: data.key,
        text: data.text
      });
    } else {
      console.log('✗ Device not found');
    }
  });

  // Heartbeat/Ping
  socket.on('ping', () => {
    socket.emit('pong', { timestamp: new Date().toISOString() });
    const device = connectedDevices.get(socket.id);
    if (device) {
      device.lastSeen = new Date().toLocaleTimeString();
    }
  });

  // Get all devices (for dashboard)
  socket.on('get-devices', () => {
    socket.emit('devices-list', {
      devices: Array.from(connectedDevices.values()).map(d => ({
        id: d.id,
        name: d.name,
        type: d.type,
        socketId: d.socketId,
        status: 'connected'
      }))
    });
  });

  // Disconnect
  socket.on('disconnect', () => {
    const device = connectedDevices.get(socket.id);
    if (device) {
      console.log('✗ Device disconnected:', device.name);
      connectedDevices.delete(socket.id);
      
      io.emit('devices-updated', {
        devices: Array.from(connectedDevices.values()).map(d => ({
          id: d.id,
          name: d.name,
          type: d.type,
          socketId: d.socketId,
          status: 'connected'
        }))
      });
    }
  });

  // Error handling
  socket.on('error', (error) => {
    console.log('✗ Socket error:', error);
  });
});

const PORT = process.env.PORT || 3000;
server.listen(PORT, () => {
  console.log(`
╔══════════════════════════════════════╗
║   📱 PHONE CONTROLLER SERVER 📱      ║
╚══════════════════════════════════════╝

🚀 Server running on: http://localhost:${PORT}

📡 Using Ngrok for public access?
   Run: ngrok http 3000
   Then update Android app with Ngrok URL

⏳ Waiting for devices to connect...

`);
});

// Graceful shutdown
process.on('SIGTERM', () => {
  console.log('✓ Server shutting down gracefully');
  server.close(() => {
    console.log('✓ Server closed');
    process.exit(0);
  });
});
