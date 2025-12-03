package com.example.homeappliances.data

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import com.example.homeappliances.utils.Constants
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AppRepository(private val bluetoothService: BluetoothService) {

    val connectionState = bluetoothService.connectionState
    
    // Parsed data
    private val _lampState = MutableStateFlow(false)
    val lampState: StateFlow<Boolean> = _lampState

    private val _plugState = MutableStateFlow(false)
    val plugState: StateFlow<Boolean> = _plugState

    private val _doorState = MutableStateFlow(Constants.DOOR_CLOSED)
    val doorState: StateFlow<String> = _doorState

    private val _temperature = MutableStateFlow(0.0f)
    val temperature: StateFlow<Float> = _temperature

    private val _doorLogs = MutableStateFlow<List<String>>(emptyList())
    val doorLogs: StateFlow<List<String>> = _doorLogs

    suspend fun connect(device: BluetoothDevice) {
        bluetoothService.connect(device)
    }

    suspend fun sendCommand(command: String) {
        bluetoothService.send(command)
        // Optimistic updates or wait for ack? 
        // For simplicity, we can update local state if it's a toggle command, 
        // but better to wait for sensor/state reading if the controller sends updates back.
        // Here we assume the controller sends updates or we just toggle for UI responsiveness.
        
        if (command == Constants.CMD_LAMP_ON) _lampState.value = true
        if (command == Constants.CMD_LAMP_OFF) _lampState.value = false
        if (command == Constants.CMD_PLUG_ON) _plugState.value = true
        if (command == Constants.CMD_PLUG_OFF) _plugState.value = false
    }

    fun disconnect() {
        bluetoothService.disconnect()
    }

    suspend fun processIncomingMessage(message: String) {
        // Simple parsing logic
        // Expecting messages like "TEMP:24.5", "DOOR:OPEN"
        val lines = message.split("\n")
        for (line in lines) {
            val cleanLine = line.trim()
            when {
                cleanLine.startsWith(Constants.PREFIX_TEMP) -> {
                    val tempStr = cleanLine.removePrefix(Constants.PREFIX_TEMP)
                    _temperature.value = tempStr.toFloatOrNull() ?: 0.0f
                }
                cleanLine.startsWith(Constants.PREFIX_DOOR) -> {
                    val state = cleanLine.removePrefix(Constants.PREFIX_DOOR)
                    _doorState.value = state
                    addDoorLog(state)
                }
            }
        }
    }
    
    private fun addDoorLog(state: String) {
        val timestamp = System.currentTimeMillis()
        val logEntry = "$state at $timestamp" // In real app, format date
        val currentList = _doorLogs.value.toMutableList()
        currentList.add(0, logEntry)
        _doorLogs.value = currentList
    }
}
