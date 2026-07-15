package com.example.phonecontroller

import android.app.Activity
import android.content.Intent
import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.MotionEvent
import android.widget.Toast
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import io.socket.client.IO
import io.socket.client.Socket
import io.socket.emitter.Emitter
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    private lateinit var socket: Socket
    private val TAG = "PhoneController"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        connectToServer()
        showMessage("Connecting to server...")
    }

    private fun connectToServer() {
        try {
            val options = IO.Options.builder()
                .setReconnection(true)
                .setReconnectionDelay(1000)
                .setReconnectionDelayMax(5000)
                .setReconnectionAttempts(Integer.MAX_VALUE)
                .build()

            // 🔴 এখানে তোমার PC IP দাও (example: 192.168.0.5)
            val SERVER_URL = "http://192.168.0.5:3000"
            
            socket = IO.socket(SERVER_URL, options)

            socket.on(Socket.EVENT_CONNECT) {
                Log.d(TAG, "✓ Server এ সংযুক্ত হয়েছে")
                showMessage("Connected to server!")
                sendDeviceInfo()
            }

            socket.on("executeAction", onExecuteAction())

            socket.on(Socket.EVENT_DISCONNECT) {
                Log.d(TAG, "✗ Server থেকে disconnected")
                showMessage("Disconnected from server")
            }

            socket.connect()
        } catch (e: Exception) {
            Log.e(TAG, "Connection error", e)
            showMessage("Connection error: ${e.message}")
        }
    }

    private fun sendDeviceInfo() {
        try {
            val info = JSONObject()
            info.put("name", "${Build.MANUFACTURER} ${Build.MODEL}")
            info.put("android_version", Build.VERSION.RELEASE)
            info.put("device_id", Build.ID)
            socket.emit("deviceInfo", info)
            Log.d(TAG, "Device info sent")
        } catch (e: Exception) {
            Log.e(TAG, "Error sending device info", e)
        }
    }

    private fun onExecuteAction(): Emitter.Listener {
        return Emitter.Listener { args ->
            try {
                val data = args[0] as JSONObject
                val action = data.getString("action")

                Log.d(TAG, "Action received: $action")

                when (action) {
                    "screenshot" -> takeScreenshot()
                    "volume_up" -> volumeUp()
                    "volume_down" -> volumeDown()
                    "volume_mute" -> volumeMute()
                    "back" -> simulateBack()
                    "home" -> simulateHome()
                    "recents" -> simulateRecents()
                    "lock" -> lockScreen()
                    "unlock" -> unlockScreen()
                    "tap" -> {
                        val x = data.optInt("x", 500)
                        val y = data.optInt("y", 500)
                        simulateTap(x, y)
                    }
                    "swipe" -> {
                        val fromX = data.optInt("fromX", 100)
                        val fromY = data.optInt("fromY", 500)
                        val toX = data.optInt("toX", 900)
                        val toY = data.optInt("toY", 500)
                        simulateSwipe(fromX, fromY, toX, toY)
                    }
                    "text_input" -> {
                        val text = data.optString("text", "")
                        inputText(text)
                    }
                    "key_press" -> {
                        val keyCode = data.optInt("keyCode", KeyEvent.KEYCODE_BACK)
                        pressKey(keyCode)
                    }
                    else -> Log.d(TAG, "Unknown action: $action")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error executing action", e)
            }
        }
    }

    private fun takeScreenshot() {
        try {\n            val intent = Intent("android.intent.action.SCREENSHOT")
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            showMessage("Screenshot taken")
            Log.d(TAG, "Screenshot initiated")
        } catch (e: Exception) {
            Log.e(TAG, "Screenshot error", e)
        }
    }

    private fun volumeUp() {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioManager.adjustVolume(AudioManager.ADJUST_RAISE, AudioManager.FLAG_SHOW_UI)
        Log.d(TAG, "Volume increased")
    }

    private fun volumeDown() {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioManager.adjustVolume(AudioManager.ADJUST_LOWER, AudioManager.FLAG_SHOW_UI)
        Log.d(TAG, "Volume decreased")
    }

    private fun volumeMute() {
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioManager.adjustVolume(AudioManager.ADJUST_MUTE, AudioManager.FLAG_SHOW_UI)
        Log.d(TAG, "Volume muted")
    }

    private fun simulateBack() {
        try {
            val intent = Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS)
            sendBroadcast(intent)
            
            val keyEvent = KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK)
            dispatchKeyEvent(keyEvent)
            Log.d(TAG, "Back button pressed")
        } catch (e: Exception) {
            Log.e(TAG, "Back button error", e)
        }
    }

    private fun simulateHome() {
        try {
            val intent = Intent(Intent.ACTION_MAIN)
            intent.addCategory(Intent.CATEGORY_HOME)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            startActivity(intent)
            Log.d(TAG, "Home button pressed")
        } catch (e: Exception) {
            Log.e(TAG, "Home button error", e)
        }
    }

    private fun simulateRecents() {
        try {
            val intent = Intent(Intent.ACTION_MAIN)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            val keyEvent = KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_APP_SWITCH)
            dispatchKeyEvent(keyEvent)
            Log.d(TAG, "Recents opened")
        } catch (e: Exception) {
            Log.e(TAG, "Recents error", e)
        }
    }

    private fun lockScreen() {
        try {
            val intent = Intent(Intent.ACTION_CLOSE_SYSTEM_DIALOGS)
            sendBroadcast(intent)
            Log.d(TAG, "Lock command sent")
        } catch (e: Exception) {
            Log.e(TAG, "Lock error", e)
        }
    }

    private fun unlockScreen() {
        try {
            Log.d(TAG, "Unlock command sent")
        } catch (e: Exception) {
            Log.e(TAG, "Unlock error", e)
        }
    }

    private fun simulateTap(x: Int, y: Int) {
        try {
            val downTime = System.currentTimeMillis()
            val eventTime = System.currentTimeMillis() + 100

            val downEvent = MotionEvent.obtain(
                downTime, eventTime,
                MotionEvent.ACTION_DOWN, x.toFloat(), y.toFloat(), 0
            )
            val upEvent = MotionEvent.obtain(
                downTime, eventTime,
                MotionEvent.ACTION_UP, x.toFloat(), y.toFloat(), 0
            )

            dispatchTouchEvent(downEvent)
            dispatchTouchEvent(upEvent)

            downEvent.recycle()
            upEvent.recycle()

            Log.d(TAG, "Tap at ($x, $y)")
        } catch (e: Exception) {
            Log.e(TAG, "Tap error", e)
        }
    }

    private fun simulateSwipe(fromX: Int, fromY: Int, toX: Int, toY: Int) {
        try {
            val downTime = System.currentTimeMillis()

            val downEvent = MotionEvent.obtain(
                downTime, downTime,
                MotionEvent.ACTION_DOWN, fromX.toFloat(), fromY.toFloat(), 0
            )
            dispatchTouchEvent(downEvent)

            for (i in 0..10) {
                val fraction = i / 10f
                val currentX = fromX + (toX - fromX) * fraction
                val currentY = fromY + (toY - fromY) * fraction
                val moveEvent = MotionEvent.obtain(
                    downTime, downTime + (i * 50),
                    MotionEvent.ACTION_MOVE, currentX, currentY, 0
                )
                dispatchTouchEvent(moveEvent)
            }

            val upEvent = MotionEvent.obtain(
                downTime, downTime + 500,
                MotionEvent.ACTION_UP, toX.toFloat(), toY.toFloat(), 0
            )
            dispatchTouchEvent(upEvent)

            Log.d(TAG, "Swipe from ($fromX, $fromY) to ($toX, $toY)")
        } catch (e: Exception) {
            Log.e(TAG, "Swipe error", e)
        }
    }

    private fun inputText(text: String) {
        try {
            for (char in text) {
                val keyCode = charToKeyCode(char)
                if (keyCode != -1) {
                    val keyEvent = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
                    dispatchKeyEvent(keyEvent)
                }
            }
            Log.d(TAG, "Text input: $text")
        } catch (e: Exception) {
            Log.e(TAG, "Text input error", e)
        }
    }

    private fun pressKey(keyCode: Int) {
        try {
            val downEvent = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
            val upEvent = KeyEvent(KeyEvent.ACTION_UP, keyCode)
            dispatchKeyEvent(downEvent)
            dispatchKeyEvent(upEvent)
            Log.d(TAG, "Key pressed: $keyCode")
        } catch (e: Exception) {
            Log.e(TAG, "Key press error", e)
        }
    }

    private fun charToKeyCode(char: Char): Int {
        return when (char) {
            'a' -> KeyEvent.KEYCODE_A
            'b' -> KeyEvent.KEYCODE_B
            'c' -> KeyEvent.KEYCODE_C
            'd' -> KeyEvent.KEYCODE_D
            'e' -> KeyEvent.KEYCODE_E
            'f' -> KeyEvent.KEYCODE_F
            'g' -> KeyEvent.KEYCODE_G
            'h' -> KeyEvent.KEYCODE_H
            'i' -> KeyEvent.KEYCODE_I
            'j' -> KeyEvent.KEYCODE_J
            'k' -> KeyEvent.KEYCODE_K
            'l' -> KeyEvent.KEYCODE_L
            'm' -> KeyEvent.KEYCODE_M
            'n' -> KeyEvent.KEYCODE_N
            'o' -> KeyEvent.KEYCODE_O
            'p' -> KeyEvent.KEYCODE_P
            'q' -> KeyEvent.KEYCODE_Q
            'r' -> KeyEvent.KEYCODE_R
            's' -> KeyEvent.KEYCODE_S
            't' -> KeyEvent.KEYCODE_T
            'u' -> KeyEvent.KEYCODE_U
            'v' -> KeyEvent.KEYCODE_V
            'w' -> KeyEvent.KEYCODE_W
            'x' -> KeyEvent.KEYCODE_X
            'y' -> KeyEvent.KEYCODE_Y
            'z' -> KeyEvent.KEYCODE_Z
            '0' -> KeyEvent.KEYCODE_0
            '1' -> KeyEvent.KEYCODE_1
            '2' -> KeyEvent.KEYCODE_2
            '3' -> KeyEvent.KEYCODE_3
            '4' -> KeyEvent.KEYCODE_4
            '5' -> KeyEvent.KEYCODE_5
            '6' -> KeyEvent.KEYCODE_6
            '7' -> KeyEvent.KEYCODE_7
            '8' -> KeyEvent.KEYCODE_8
            '9' -> KeyEvent.KEYCODE_9
            ' ' -> KeyEvent.KEYCODE_SPACE
            else -> -1
        }
    }

    private fun showMessage(message: String) {
        runOnUiThread {
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            Log.d(TAG, message)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (socket.connected()) {
            socket.disconnect()
        }
    }
}
