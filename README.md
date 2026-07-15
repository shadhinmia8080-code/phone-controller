# 📱 Phone Controller

A powerful web-based admin panel to control Android devices remotely using WebSocket connections.

## ✨ Features

- 🎛️ Real-time device control
- 📸 Screenshot capture
- 🔊 Volume control
- 🔙 Navigation (Back, Home, Recents)
- 🔒 Device lock
- 📡 Multiple device support
- 📊 Live device monitoring
- 🔄 Real-time updates via Socket.IO

## 🚀 Quick Start

### Prerequisites
- Node.js (v14 or higher)
- npm or yarn

### Installation

1. **Clone the repository**
```bash
git clone https://github.com/shadhinmia8080-code/phone-controller.git
cd phone-controller
```

2. **Install dependencies**
```bash
npm install
```

3. **Start the server**
```bash
npm start
```

The server will run on `http://localhost:3000`

### Access Admin Panel

```
http://localhost:3000/admin
```

## 📱 Android App Setup

### Requirements
- Android Studio
- Android SDK 21+
- Socket.IO library

### Dependencies

Add to `build.gradle` (Module: app):
```gradle
implementation 'io.socket:socket.io-client:2.1.0'
```

### Configuration

In `MainActivity.kt`, update the server URL:
```kotlin
socket = IO.socket("http://YOUR_PC_IP:3000", options)
```

Replace `YOUR_PC_IP` with your computer's IP address (e.g., 192.168.0.5)

### Required Permissions

Add to `AndroidManifest.xml`:
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

## 📊 API Endpoints

### Get Connected Devices
```
GET /api/devices

Response:
{
  "success": true,
  "devices": [...],
  "count": 2
}
```

### Send Action to Device
```
POST /api/action

Body:
{
  "deviceId": "socket-id",
  "action": "screenshot"
}
```

## 🎮 Available Actions

- `screenshot` - Capture device screen
- `volume_up` - Increase volume
- `volume_down` - Decrease volume
- `back` - Simulate back button
- `home` - Go to home screen
- `recents` - Show recent apps
- `lock` - Lock the device

## 🔧 Project Structure

```
phone-controller/
├── server.js          # Express & Socket.IO server
├── package.json       # Dependencies
├── public/
│   ├── admin.html     # Admin control panel
│   └── index.html     # Home page
└── README.md          # This file
```

## 🌐 Remote Access

For remote access from outside your network, use ngrok:

```bash
ngrok http 3000
```

Then use the provided URL in your Android app.

## 📝 License

ISC

## 👨‍💻 Author

Shadhin Mia

## 🤝 Support

For issues and suggestions, please open an issue on GitHub.
