const express = require('express');
const http = require('http');
const socketIO = require('socket.io');
const path = require('path');

const app = express();
const server = http.createServer(app);
const io = socketIO(server, {
  cors: { 
    origin: "*",
    methods: ["GET", "POST"]
  }
});

// Serve static files from public folder
app.use(express.static('public'));
app.use(express.json());

// Store all connected devices
let connectedDevices = {};

// Handle socket connections
io.on('connection', (socket) => {
  console.log('✓ New device connected:', socket.id);
  
  // Add device to list
  connectedDevices[socket.id] = {
    id: socket.id,
    name: `Device ${Object.keys(connectedDevices).length + 1}`,
    status: 'connected',
    connectedAt: new Date().toLocaleTimeString()
  };
  
  // Broadcast updated device list to all admins
  io.emit('updateDevices', Object.values(connectedDevices));
  console.log(`Total devices connected: ${Object.keys(connectedDevices).length}`);

  // Handle control actions from admin panel
  socket.on('action', (data) => {
    console.log('Action received:', data);
    
    if (data.deviceId) {
      // Send to specific device
      io.to(data.deviceId).emit('executeAction', {
        action: data.action,
        timestamp: new Date().toLocaleTimeString()
      });
      console.log(`Action "${data.action}" sent to device ${data.deviceId}`);
    } else {
      // Broadcast to all devices
      io.emit('executeAction', {
        action: data.action,
        timestamp: new Date().toLocaleTimeString()
      });
      console.log(`Action "${data.action}" broadcast to all devices`);
    }
  });

  // Handle device disconnect
  socket.on('disconnect', () => {
    console.log('✗ Device disconnected:', socket.id);
    delete connectedDevices[socket.id];
    io.emit('updateDevices', Object.values(connectedDevices));
    console.log(`Total devices connected: ${Object.keys(connectedDevices).length}`);
  });

  // Handle device info update
  socket.on('deviceInfo', (info) => {
    if (connectedDevices[socket.id]) {
      connectedDevices[socket.id] = {
        ...connectedDevices[socket.id],
        ...info
      };
      io.emit('updateDevices', Object.values(connectedDevices));
    }
  });
});

// API Routes
app.get('/api/devices', (req, res) => {
  res.json({
    success: true,
    devices: Object.values(connectedDevices),
    count: Object.keys(connectedDevices).length
  });
});

app.post('/api/action', (req, res) => {
  const { deviceId, action } = req.body;
  
  if (deviceId && connectedDevices[deviceId]) {
    io.to(deviceId).emit('executeAction', {
      action: action,
      timestamp: new Date().toLocaleTimeString()
    });
    res.json({ success: true, message: `Action "${action}" sent to device` });
  } else {
    res.status(400).json({ success: false, message: 'Device not found' });
  }
});

// Start server
const PORT = process.env.PORT || 3000;
server.listen(PORT, () => {
  console.log('\n╔════════════════════════════════╗');
  console.log('║   📱 Phone Controller Server   ║');
  console.log('║   ✓ Running on Port 3000      ║');
  console.log('╚════════════════════════════════╝\n');
  console.log('🌐 Admin Panel: http://localhost:3000/admin');
  console.log('📡 Server: http://localhost:3000');
  console.log('\nWaiting for devices to connect...\n');
});
