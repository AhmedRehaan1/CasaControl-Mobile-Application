package com.example.homeappliances.data

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.util.Log
import com.example.homeappliances.utils.Constants
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

class BluetoothService(private val adapter: BluetoothAdapter?) {

    private var socket: BluetoothSocket? = null
    private var outputStream: OutputStream? = null
    private var inputStream: InputStream? = null
    
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: StateFlow<ConnectionState> = _connectionState

    private val _incomingMessages = MutableStateFlow<String?>(null)
    val incomingMessages: StateFlow<String?> = _incomingMessages

    private var isRunning = false

    sealed class ConnectionState {
        object Disconnected : ConnectionState()
        object Connecting : ConnectionState()
        data class Connected(val deviceName: String) : ConnectionState()
        data class Error(val message: String) : ConnectionState()
    }

    @SuppressLint("MissingPermission")
    suspend fun connect(device: BluetoothDevice) {
        if (adapter == null) {
            _connectionState.value = ConnectionState.Error("Bluetooth not supported")
            return
        }

        _connectionState.value = ConnectionState.Connecting

        withContext(Dispatchers.IO) {
            try {
                val uuid = UUID.fromString(Constants.SPP_UUID)
                socket = device.createRfcommSocketToServiceRecord(uuid)
                adapter.cancelDiscovery()
                socket?.connect()

                outputStream = socket?.outputStream
                inputStream = socket?.inputStream
                
                _connectionState.value = ConnectionState.Connected(device.name ?: "Unknown Device")
                isRunning = true
                listenForData()
                
            } catch (e: IOException) {
                Log.e("BluetoothService", "Connection failed", e)
                closeConnection()
                _connectionState.value = ConnectionState.Error("Connection failed: ${e.message}")
            }
        }
    }

    private fun listenForData() {
        val buffer = ByteArray(1024)
        var bytes: Int

        while (isRunning) {
            try {
                bytes = inputStream?.read(buffer) ?: break
                if (bytes > 0) {
                    val message = String(buffer, 0, bytes)
                    // Simple line buffering could be added here if messages are fragmented
                    // For now, assuming messages come in chunks or full lines
                    _incomingMessages.value = message
                }
            } catch (e: IOException) {
                Log.e("BluetoothService", "Read failed", e)
                _connectionState.value = ConnectionState.Disconnected
                break
            }
        }
    }

    suspend fun send(message: String) {
        withContext(Dispatchers.IO) {
            try {
                outputStream?.write(message.toByteArray())
            } catch (e: IOException) {
                Log.e("BluetoothService", "Write failed", e)
                _connectionState.value = ConnectionState.Error("Failed to send command")
                closeConnection()
            }
        }
    }

    fun disconnect() {
        closeConnection()
    }

    private fun closeConnection() {
        isRunning = false
        try {
            socket?.close()
        } catch (e: IOException) {
            Log.e("BluetoothService", "Close failed", e)
        }
        socket = null
        outputStream = null
        inputStream = null
        _connectionState.value = ConnectionState.Disconnected
    }
}
